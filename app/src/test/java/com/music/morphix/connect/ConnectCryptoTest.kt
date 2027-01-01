package com.music.morphix.connect

import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPair
import java.security.interfaces.ECPublicKey
import java.security.spec.ECPrivateKeySpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The phone's half of Morphix Connect's crypto against the vector the
 * desktop's crypto.ts produces (desktop/src/connect/crypto.test.ts in Morphix-PC holds
 * the same numbers). A difference here is a phone and a PC that can never
 * pair, so both tests change together or not at all.
 */
class ConnectCryptoTest {

    private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private val clientPriv = hex("11".repeat(32))
    private val clientPub = hex(
        "040217e617f0b6443928278f96999e69a23a4f2c152bdf6d6cdf66e5b80282d4ed" +
            "194a7debcb97712d2dda3ca85aa8765a56f45fc758599652f2897c65306e5794",
    )
    private val serverPub = hex(
        "04d65a93977caa3d1b081852ff57a79e465f1660577304baead505dd3a48589cf3" +
            "50185e895372df6221ea3a137557e473fddb6755f05bd507c3c533fce9c91285",
    )
    private val clientNonce = hex("000102030405060708090a0b0c0d0e0f")
    private val serverNonce = hex("101112131415161718191a1b1c1d1e1f")

    @Test
    fun matchesTheDesktopVector() {
        val template = ConnectCrypto.generateKeyPair().public as ECPublicKey
        val clientPublic = ConnectCrypto.decodePublic(clientPub, template)
        assertArrayEquals(clientPub, ConnectCrypto.encodePublic(clientPublic))
        val clientPrivate = KeyFactory.getInstance("EC")
            .generatePrivate(ECPrivateKeySpec(BigInteger(1, clientPriv), template.params))
        val shared = ConnectCrypto.agree(KeyPair(clientPublic, clientPrivate), ConnectCrypto.decodePublic(serverPub, template))
        assertArrayEquals(hex("ccfc261f58193c98ca4ad4a53bbac6f0ee29bc4d48438090446908622ca79af6"), shared)

        val transcript = ConnectCrypto.transcript("pc-1", "phone-1", clientNonce, serverNonce, clientPub, serverPub)
        assertArrayEquals(hex("7ae0a3f7efff4592033a240622fcb3d26c801b99406a2e5f0e4c7f5bfba37816"), transcript)
        assertEquals("337893", ConnectCrypto.pairingCode(shared, transcript))

        val key = ConnectCrypto.pairingKey(shared, transcript)
        assertArrayEquals(hex("cf5356a9275fe3c29aa11ba91ef459bd15f46d080045f435262be9d626dc209e"), key)

        val (c2s, s2c) = ConnectCrypto.sessionKeys(key, clientNonce, serverNonce)
        assertArrayEquals(hex("363b06b92c52b73efa3cad8288eed6e1447f8d520041a2b28fb05e3b56a71fdc"), c2s)
        assertArrayEquals(hex("71b67b0b7ac18a57c5435665f0181dc46874af774828f0e3660f9f5966aa75cd"), s2c)

        // The desktop's first sealed frame, opened by the phone's side of the channel.
        val frame = hex("0000000000000001f7375f931f818d72f486261735da07ddd846bc225e596cedf7e2d0577c")
        val phone = ConnectCrypto.Channel(sendKey = s2c, receiveKey = c2s)
        assertEquals("{\"t\":\"ready\"}", phone.open(frame)?.decodeToString())
        // And never twice.
        assertNull(phone.open(frame))

        val desktop = ConnectCrypto.Channel(sendKey = c2s, receiveKey = s2c)
        assertArrayEquals(frame, desktop.seal("{\"t\":\"ready\"}".toByteArray()))
    }

    @Test
    fun forgedFramesAreRefused() {
        val key = ByteArray(32) { 7 }
        val (c2s, s2c) = ConnectCrypto.sessionKeys(key, clientNonce, serverNonce)
        val sealed = ConnectCrypto.Channel(c2s, s2c).seal("hello".toByteArray())
        sealed[sealed.size - 1] = (sealed.last() + 1).toByte()
        assertNull(ConnectCrypto.Channel(s2c, c2s).open(sealed))
    }

    @Test
    fun durationsRoundTrip() {
        assertEquals(225_000L, parseDurationMs("3:45"))
        assertEquals(3_723_000L, parseDurationMs("1:02:03"))
        assertEquals("3:45", formatDuration(225_000L))
        assertEquals("1:02:03", formatDuration(3_723_000L))
    }
}
