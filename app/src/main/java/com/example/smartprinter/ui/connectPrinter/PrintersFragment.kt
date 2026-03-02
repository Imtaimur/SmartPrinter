package com.example.smartprinter.ui.connectPrinter

import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartprinter.data.localData.Printers
import com.example.smartprinter.databinding.FragmentPrintersBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.InetSocketAddress
import java.net.Socket

class PrintersFragment : Fragment() {

    private lateinit var binding: FragmentPrintersBinding
    private lateinit var printersAdapters: PrintersAdapters
    private lateinit var nsdManager: NsdManager

    private val discoveryListeners = mutableListOf<NsdManager.DiscoveryListener>()
    private val printers = mutableListOf<Printers>()

    private val serviceTypes = listOf(
        "_ipp._tcp.",
        "_ipps._tcp.",
        "_printer._tcp.",
        "_pdl-datastream._tcp."
    )

    private val DISCOVERY_TIMEOUT = 20000L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPrintersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        nsdManager = requireContext().getSystemService(NsdManager::class.java) as NsdManager

        setupRecyclerView()
        startPrinterDiscovery()
    }

    private fun setupRecyclerView() {
        binding.rvPrinters.layoutManager = LinearLayoutManager(requireContext())
        printersAdapters = PrintersAdapters(printers) { printer ->
            connectToPrinter(printer)
        }
        binding.rvPrinters.adapter = printersAdapters
    }

    private fun startPrinterDiscovery() {
        printers.clear()
        printersAdapters.notifyDataSetChanged()
        binding.tvStatus.text = "Scanning Printers..."
        binding.progressIndicator.visibility = View.VISIBLE

        discoveryListeners.clear()

        serviceTypes.forEach { serviceType ->
            val listener = createDiscoveryListener(serviceType)
            discoveryListeners.add(listener)

            try {
                nsdManager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
                Log.d("PrinterScan", "Started discovery for $serviceType")
            } catch (e: Exception) {
                Log.e("PrinterScan", "Failed to start discovery for $serviceType", e)
            }
        }

        lifecycleScope.launch {
            withTimeoutOrNull(DISCOVERY_TIMEOUT) {
                while (true) delay(500)
            }

            withContext(Dispatchers.Main) {
                stopDiscovery()
                binding.progressIndicator.visibility = View.INVISIBLE
                binding.tvStatus.text =
                    if (printers.isEmpty()) "No Printer Found" else "${printers.size} Printer(s) Found"
            }
        }
    }

    private fun createDiscoveryListener(serviceType: String): NsdManager.DiscoveryListener {
        return object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(serviceTypeName: String?) {
                Log.d("PrinterScan", "Discovery started for $serviceTypeName")
            }

            override fun onDiscoveryStopped(serviceTypeName: String?) {
                Log.d("PrinterScan", "Discovery stopped for $serviceTypeName")
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                Log.d("PrinterScan", "Service found: ${serviceInfo.serviceName} (${serviceInfo.serviceType})")
                resolvePrinter(serviceInfo)
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo?) {
                Log.d("PrinterScan", "Service lost: ${serviceInfo?.serviceName}")
            }

            override fun onStartDiscoveryFailed(serviceTypeName: String?, errorCode: Int) {
                Log.e("PrinterScan", "Start discovery failed for $serviceTypeName: $errorCode")
            }

            override fun onStopDiscoveryFailed(serviceTypeName: String?, errorCode: Int) {
                Log.e("PrinterScan", "Stop discovery failed: $errorCode")
            }
        }
    }

    private fun resolvePrinter(serviceInfo: NsdServiceInfo) {
        nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
            override fun onResolveFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {
                Log.e("PrinterScan", "Resolve failed: $errorCode for ${serviceInfo?.serviceName}")
            }

            override fun onServiceResolved(resolvedServiceInfo: NsdServiceInfo?) {
                resolvedServiceInfo?.let { info ->
                    val host = info.host?.hostAddress ?: return
                    val port = if (info.port > 0) info.port else 9100
                    val name = info.serviceName
                    val type = info.serviceType ?: "unknown"

                    if (printers.none { it.ip == host }) {
                        val printer = Printers(name, host, port)
                        printers.add(printer)

                        requireActivity().runOnUiThread {
                            printersAdapters.notifyDataSetChanged()
                            binding.tvStatus.text = "${printers.size} Printer(s) Found"
                        }

                        Log.d("PrinterScan", "Resolved printer: $name | IP: $host | Port: $port | Type: $type")
                    }
                }
            }
        })
    }

    private fun connectToPrinter(printer: Printers) {
        lifecycleScope.launch {
            try {
                val portToUse = if (printer.port > 0) printer.port else 9100
                val socket = Socket()
                socket.connect(InetSocketAddress(printer.ip, portToUse), 5000)
                socket.close()

                withContext(Dispatchers.Main) {
                    binding.tvStatus.text = "Connected successfully to ${printer.name} (Port: $portToUse)"
                }
                Log.d("PrinterScan", "Connected to ${printer.name} at ${printer.ip}:$portToUse")
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.tvStatus.text = "Connection failed to ${printer.name}: ${e.message}"
                }
                Log.e("PrinterScan", "Connect failed to ${printer.ip}:${printer.port}", e)
            }
        }
    }

    private fun stopDiscovery() {
        discoveryListeners.forEach { listener ->
            try {
                nsdManager.stopServiceDiscovery(listener)
                Log.d("PrinterScan", "Stopped discovery listener")
            } catch (e: Exception) {
                Log.e("PrinterScan", "Failed to stop discovery", e)
            }
        }
        discoveryListeners.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopDiscovery()
    }
}