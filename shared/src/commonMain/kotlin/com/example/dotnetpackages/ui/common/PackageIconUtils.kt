package com.example.dotnetpackages.ui.common

import dotnetpackages.shared.generated.resources.Res
import dotnetpackages.shared.generated.resources.ic_awssdk_core
import dotnetpackages.shared.generated.resources.ic_azure_core
import dotnetpackages.shared.generated.resources.ic_azure_identity
import dotnetpackages.shared.generated.resources.ic_microsoft_bcl_asyncinterfaces
import dotnetpackages.shared.generated.resources.ic_microsoft_entityframeworkcore
import dotnetpackages.shared.generated.resources.ic_microsoft_extensions_dependencyinjection
import dotnetpackages.shared.generated.resources.ic_microsoft_extensions_diagnostics_abstractions
import dotnetpackages.shared.generated.resources.ic_microsoft_extensions_http
import dotnetpackages.shared.generated.resources.ic_microsoft_extensions_logging
import dotnetpackages.shared.generated.resources.ic_microsoft_win32_systemevents
import dotnetpackages.shared.generated.resources.ic_newtonsoft_json
import dotnetpackages.shared.generated.resources.ic_serilog
import dotnetpackages.shared.generated.resources.ic_system_diagnostics_eventlog
import dotnetpackages.shared.generated.resources.ic_system_drawing_common
import dotnetpackages.shared.generated.resources.ic_system_memory_data
import dotnetpackages.shared.generated.resources.ic_system_security_cryptography_pkcs
import dotnetpackages.shared.generated.resources.ic_system_text_json
import dotnetpackages.shared.generated.resources.ic_system_windows_extensions
import org.jetbrains.compose.resources.DrawableResource

fun getPackageDrawableResource(packageId: String): DrawableResource? {
    return when (packageId) {
        "Newtonsoft.Json" -> Res.drawable.ic_newtonsoft_json
        "Microsoft.Extensions.DependencyInjection" -> Res.drawable.ic_microsoft_extensions_dependencyinjection
        "Microsoft.Extensions.Logging" -> Res.drawable.ic_microsoft_extensions_logging
        "System.Text.Json" -> Res.drawable.ic_system_text_json
        "Microsoft.Bcl.AsyncInterfaces" -> Res.drawable.ic_microsoft_bcl_asyncinterfaces
        "Azure.Core" -> Res.drawable.ic_azure_core
        "Serilog" -> Res.drawable.ic_serilog
        "System.Diagnostics.EventLog" -> Res.drawable.ic_system_diagnostics_eventlog
        "System.Drawing.Common" -> Res.drawable.ic_system_drawing_common
        "Microsoft.Extensions.Http" -> Res.drawable.ic_microsoft_extensions_http
        "Microsoft.Win32.SystemEvents" -> Res.drawable.ic_microsoft_win32_systemevents
        "Microsoft.EntityFrameworkCore" -> Res.drawable.ic_microsoft_entityframeworkcore
        "System.Security.Cryptography.Pkcs" -> Res.drawable.ic_system_security_cryptography_pkcs
        "System.Windows.Extensions" -> Res.drawable.ic_system_windows_extensions
        "System.Memory.Data" -> Res.drawable.ic_system_memory_data
        "Microsoft.Extensions.Diagnostics.Abstractions" -> Res.drawable.ic_microsoft_extensions_diagnostics_abstractions
        "Azure.Identity" -> Res.drawable.ic_azure_identity
        "AWSSDK.Core" -> Res.drawable.ic_awssdk_core
        else -> null
    }
}
