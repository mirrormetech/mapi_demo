package com.mirrormetech.app.mapidemo

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.net.NetworkInterface
import java.net.Inet4Address
import android.util.Log


class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var httpServer: MyHttpServer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 启动 HTTP 服务器
        httpServer = MyHttpServer(this)
        httpServer.startServer()

        // 设置 WebView
        webView = findViewById(R.id.web_view)
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()

        // 加载本地服务器页面
        webView.loadUrl("file:///android_asset/index.html")

        val localUrl = "http://${getLocalIpAddress()}:8080/index.html"
        Log.d("MainActivity", "测试功能可以访问：$localUrl")
    }

    override fun onDestroy() {
        super.onDestroy()
        // 停止 HTTP 服务器
        httpServer.stopServer()
    }

    fun getLocalIpAddress(): String {
        try {
            val en = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val intf = en.nextElement()
                val addrs = intf.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress!!
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "0.0.0.0"
    }
}
