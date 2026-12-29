package com.novacity.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** استعلام SA-MP القياسي (UDP, opcode 'i') لجلب عدد اللاعبين. */
object SampQuery {

    /** يرجع (المتصلين، الحد الأقصى) أو null لو السيرفر ما رد. */
    suspend fun players(host: String, port: Int, timeoutMs: Int = 2000): Pair<Int, Int>? =
        withContext(Dispatchers.IO) {
            try {
                val addr = InetAddress.getAllByName(host).firstOrNull { it is Inet4Address }
                    ?: return@withContext null
                val ip = addr.address
                val req = ByteArray(11)
                "SAMP".toByteArray(Charsets.US_ASCII).copyInto(req, 0)
                ip.copyInto(req, 4)
                req[8] = (port and 0xFF).toByte()
                req[9] = ((port shr 8) and 0xFF).toByte()
                req[10] = 'i'.code.toByte()

                DatagramSocket().use { socket ->
                    socket.soTimeout = timeoutMs
                    socket.send(DatagramPacket(req, req.size, addr, port))
                    val buf = ByteArray(512)
                    val packet = DatagramPacket(buf, buf.size)
                    socket.receive(packet)
                    if (packet.length < 16) return@withContext null
                    val bb = ByteBuffer.wrap(buf, 0, packet.length).order(ByteOrder.LITTLE_ENDIAN)
                    val players = bb.getShort(12).toInt() and 0xFFFF
                    val max = bb.getShort(14).toInt() and 0xFFFF
                    players to max
                }
            } catch (e: Exception) {
                null
            }
        }
}
