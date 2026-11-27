/****************************************************************************************
 * Copyright (c) 2019 Mike Hardy <github@mikehardy.net>                                 *
 *                                                                                      *
 * This program is free software; you can redistribute it and/or modify it under        *
 * the terms of the GNU General Public License as published by the Free Software        *
 * Foundation; either version 3 of the License, or (at your option) any later           *
 * version.                                                                             *
 *                                                                                      *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY      *
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A      *
 * PARTICULAR PURPOSE. See the GNU General Public License for more details.             *
 *                                                                                      *
 * You should have received a copy of the GNU General Public License along with         *
 * this program.  If not, see <http://www.gnu.org/licenses/>.                           *
 ****************************************************************************************/
package com.ichi2.libanki.sync

import com.ichi2.anki.AnkiDroidApp
import okhttp3.OkHttpClient
import timber.log.Timber
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.TrustManager

/**
 * Provides modern TLS via Conscrypt and a bundled Mozilla CA trust store,
 * so sync works on devices whose OS TLS stack or CA roots are outdated.
 */
class Tls12SocketFactory private constructor(
    private val delegate: SSLSocketFactory
) : SSLSocketFactory() {

    override fun getDefaultCipherSuites(): Array<String> = delegate.defaultCipherSuites

    override fun getSupportedCipherSuites(): Array<String> = delegate.supportedCipherSuites

    @Throws(IOException::class)
    override fun createSocket(s: Socket, host: String, port: Int, autoClose: Boolean): Socket {
        return patch(delegate.createSocket(s, host, port, autoClose))
    }

    @Throws(IOException::class)
    override fun createSocket(host: String, port: Int): Socket {
        return patch(delegate.createSocket(host, port))
    }

    @Throws(IOException::class)
    override fun createSocket(
        host: String,
        port: Int,
        localHost: InetAddress,
        localPort: Int
    ): Socket {
        return patch(delegate.createSocket(host, port, localHost, localPort))
    }

    @Throws(IOException::class)
    override fun createSocket(host: InetAddress, port: Int): Socket {
        return patch(delegate.createSocket(host, port))
    }

    @Throws(IOException::class)
    override fun createSocket(
        address: InetAddress,
        port: Int,
        localAddress: InetAddress,
        localPort: Int
    ): Socket {
        return patch(delegate.createSocket(address, port, localAddress, localPort))
    }

    private fun patch(s: Socket): Socket {
        if (s is SSLSocket) {
            s.enabledProtocols = s.supportedProtocols
        }
        return s
    }

    companion object {
        /**
         * Configure the OkHttpClient to use Conscrypt's TLS engine with
         * a trust store that merges the system roots and a bundled Mozilla
         * CA bundle (assets/mozilla-cacerts.pem).
         */
        fun enableTls12OnPreLollipop(client: OkHttpClient.Builder): OkHttpClient.Builder {
            try {
                Timber.d("Configuring Conscrypt TLS with bundled CA trust store")
                val bundledKeyStore = loadBundledCaCerts()
                val trustManager = UnifiedTrustManager(bundledKeyStore)

                val sc = SSLContext.getInstance("TLS")
                sc.init(null, arrayOf<TrustManager>(trustManager), null)
                client.sslSocketFactory(Tls12SocketFactory(sc.socketFactory), trustManager)
            } catch (e: Exception) {
                Timber.e(e, "Failed to configure Conscrypt TLS + bundled CAs")
            }
            return client
        }

        private fun loadBundledCaCerts(): KeyStore {
            val keyStore = KeyStore.getInstance(KeyStore.getDefaultType())
            keyStore.load(null, null)

            val cf = CertificateFactory.getInstance("X.509")
            val pem = AnkiDroidApp.getResourceAsStream("assets/mozilla-cacerts.pem")
                .bufferedReader().readText()

            val certRegex = Regex(
                "-----BEGIN CERTIFICATE-----[\\s\\S]*?-----END CERTIFICATE-----"
            )
            var count = 0
            for (match in certRegex.findAll(pem)) {
                try {
                    val certBytes = match.value.toByteArray()
                    val cert = cf.generateCertificate(certBytes.inputStream())
                    keyStore.setCertificateEntry("mozilla-ca-$count", cert)
                    count++
                } catch (e: Exception) {
                    Timber.w(e, "Skipping unparseable cert at index $count")
                }
            }
            Timber.d("Loaded %d bundled CA certificates", count)
            return keyStore
        }
    }
}
