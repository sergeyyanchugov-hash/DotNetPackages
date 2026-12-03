package com.example.dotnetpackages.data.repository

import com.example.dotnetpackages.data.model.PackageDto
import com.example.dotnetpackages.data.model.PackageVersionDto
import kotlinx.coroutines.delay

class MockPackageRepository : PackageRepository {

    private val packages = listOf(
        PackageDto(
            id = "Newtonsoft.Json",
            version = "13.0.4",
            description = "Json.NET is a popular high-performance JSON framework for .NET",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/newtonsoft.json/13.0.4/icon",
            versions = listOf(PackageVersionDto("3.5.8"), PackageVersionDto("4.0.1"), PackageVersionDto("4.0.2"), PackageVersionDto("4.0.3"), PackageVersionDto("4.0.4"), PackageVersionDto("4.0.5")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.Extensions.DependencyInjection",
            version = "10.0.14",
            description = "Default implementation of dependency injection for Microsoft.Extensions.DependencyInjection.",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.extensions.dependencyinjection/10.0.14/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.0.1"), PackageVersionDto("1.0.2"), PackageVersionDto("1.1.0"), PackageVersionDto("1.1.1"), PackageVersionDto("2.0.0")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.Extensions.Logging",
            version = "10.0.14",
            description = "Logging infrastructure default implementation for Microsoft.Extensions.Logging.",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.extensions.logging/10.0.14/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.0.1"), PackageVersionDto("1.0.2"), PackageVersionDto("1.1.0"), PackageVersionDto("1.1.1"), PackageVersionDto("1.1.2")),
            dependencies = listOf("Microsoft.Extensions.DependencyInjection")
        ),
        PackageDto(
            id = "System.Text.Json",
            version = "10.0.14",
            description = "Provides high-performance and low-allocating types that serialize objects to JavaScript Object Notation (JSON) text and deserialize JSON text to objects, with UTF-8 support built-in. Also provides types to read and write JSON text encoded as UTF-8, and to create an in-memory document object model (DOM), that is read-only, for random access of the JSON elements within a structured view of the data.  The System.Text.Json library is built-in as part of the shared framework in .NET Runtime. The package can be installed when you need to use it in other target frameworks.",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.text.json/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.6.0"), PackageVersionDto("4.7.0"), PackageVersionDto("4.7.1"), PackageVersionDto("4.7.2"), PackageVersionDto("5.0.0"), PackageVersionDto("5.0.1")),
            dependencies = listOf("Microsoft.Bcl.AsyncInterfaces")
        ),
        PackageDto(
            id = "Microsoft.Bcl.AsyncInterfaces",
            version = "10.0.14",
            description = "Provides the IAsyncEnumerable<T> and IAsyncDisposable interfaces and helper types for .NET Standard 2.0. This package is not required starting with .NET Standard 2.1 and .NET Core 3.0.",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.bcl.asyncinterfaces/10.0.14/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.1.0"), PackageVersionDto("1.1.1"), PackageVersionDto("5.0.0"), PackageVersionDto("6.0.0"), PackageVersionDto("7.0.0")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Azure.Core",
            version = "1.64.0",
            description = "This is the implementation of the Azure Client Pipeline",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/azure.core/1.64.0/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.0.1"), PackageVersionDto("1.0.2"), PackageVersionDto("1.1.0"), PackageVersionDto("1.2.0"), PackageVersionDto("1.2.1")),
            dependencies = listOf("System.Text.Json", "Microsoft.Bcl.AsyncInterfaces")
        ),
        PackageDto(
            id = "Serilog",
            version = "4.4.0",
            description = "Simple .NET logging with fully-structured events",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/serilog/4.4.0/icon",
            versions = listOf(PackageVersionDto("0.1.6"), PackageVersionDto("0.1.7"), PackageVersionDto("0.1.8"), PackageVersionDto("0.1.9"), PackageVersionDto("0.1.10"), PackageVersionDto("0.1.11")),
            dependencies = listOf("Microsoft.Extensions.Logging")
        ),
        PackageDto(
            id = "Microsoft.IdentityModel.Abstractions",
            version = "8.23.0",
            description = "A package containing thin abstractions for Microsoft.IdentityModel.",
            iconUrl = "",
            versions = listOf(PackageVersionDto("6.18.0"), PackageVersionDto("6.19.0"), PackageVersionDto("6.20.0"), PackageVersionDto("6.21.0"), PackageVersionDto("6.22.0"), PackageVersionDto("6.22.1")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.Identity.Client",
            version = "4.92.0",
            description = "This package contains the binaries of the Microsoft Authentication Library for .NET (MSAL.NET).       MSAL.NET makes it easy to obtain tokens from the Microsoft identity platform for developers (formerly Azure AD v2.0) signing-in users with work & school accounts, Microsoft personal accounts, and social identities via Azure AD B2C. These tokens provide access to Microsoft Cloud API and any other API secured by the Microsoft identity platform. This version supports adding authentication functionality to your .NET based clients - .NET, .NET Framework, .NET MAUI",
            iconUrl = "",
            versions = listOf(PackageVersionDto("2.6.1"), PackageVersionDto("2.6.2"), PackageVersionDto("2.7.0"), PackageVersionDto("2.7.1"), PackageVersionDto("3.0.8"), PackageVersionDto("3.0.9")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "System.Diagnostics.EventLog",
            version = "10.0.14",
            description = "Provides the System.Diagnostics.EventLog class, which allows the applications to use the Windows event log service.  Commonly Used Types: System.Diagnostics.EventLog",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.diagnostics.eventlog/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.5.0"), PackageVersionDto("4.6.0"), PackageVersionDto("4.7.0"), PackageVersionDto("5.0.0"), PackageVersionDto("5.0.1"), PackageVersionDto("6.0.0")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "System.Drawing.Common",
            version = "10.0.14",
            description = "Provides access to GDI+ graphics functionality.        Commonly Used Types:       System.Drawing.Bitmap       System.Drawing.BitmapData       System.Drawing.Brush       System.Drawing.Font       System.Drawing.Graphics       System.Drawing.Icon        Since .NET 7, non-Windows platforms are not supported, even with the runtime configuration switch. See https://aka.ms/systemdrawingnonwindows for more information.",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.drawing.common/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.5.0"), PackageVersionDto("4.5.1"), PackageVersionDto("4.5.2"), PackageVersionDto("4.6.0"), PackageVersionDto("4.6.1"), PackageVersionDto("4.6.2")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.Extensions.Http",
            version = "10.0.14",
            description = "The HttpClient factory is a pattern for configuring and retrieving named HttpClients in a composable way. The HttpClient factory provides extensibility to plug in DelegatingHandlers that address cross-cutting concerns such as service location, load balancing, and reliability. The default HttpClient factory provides built-in diagnostics and logging and manages the lifetimes of connections in a performant way.  Commonly Used Types: System.Net.Http.IHttpClientFactory",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.extensions.http/10.0.14/icon",
            versions = listOf(PackageVersionDto("2.1.0"), PackageVersionDto("2.1.1"), PackageVersionDto("2.2.0"), PackageVersionDto("3.0.0"), PackageVersionDto("3.0.1"), PackageVersionDto("3.0.2")),
            dependencies = listOf("Microsoft.Extensions.DependencyInjection")
        ),
        PackageDto(
            id = "Microsoft.Win32.SystemEvents",
            version = "10.0.14",
            description = "Provides access to Windows system event notifications.  Commonly Used Types: Microsoft.Win32.SystemEvents",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.win32.systemevents/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.5.0"), PackageVersionDto("4.6.0"), PackageVersionDto("4.7.0"), PackageVersionDto("5.0.0"), PackageVersionDto("6.0.0"), PackageVersionDto("6.0.1")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.EntityFrameworkCore",
            version = "10.0.14",
            description = "Entity Framework Core is a modern object-database mapper for .NET. It supports LINQ queries, change tracking, updates, and schema migrations. EF Core works with SQL Server, Azure SQL Database, SQLite, Azure Cosmos DB, MySQL, PostgreSQL, and other databases through a provider plugin API.  Commonly Used Types: Microsoft.EntityFrameworkCore.DbContext Microsoft.EntityFrameworkCore.DbSet",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.entityframeworkcore/10.0.14/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.0.1"), PackageVersionDto("1.0.2"), PackageVersionDto("1.0.3"), PackageVersionDto("1.0.4"), PackageVersionDto("1.0.5")),
            dependencies = listOf("Microsoft.Extensions.Logging", "Microsoft.Extensions.DependencyInjection")
        ),
        PackageDto(
            id = "System.Security.Cryptography.Pkcs",
            version = "10.0.14",
            description = "Provides support for PKCS and CMS algorithms.  Commonly Used Types: System.Security.Cryptography.Pkcs.EnvelopedCms",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.security.cryptography.pkcs/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.0.0"), PackageVersionDto("4.3.0"), PackageVersionDto("4.4.0"), PackageVersionDto("4.5.0"), PackageVersionDto("4.5.1"), PackageVersionDto("4.5.2")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "System.Windows.Extensions",
            version = "10.0.14",
            description = "Provides miscellaneous Windows-specific types  Commonly Used Types: System.Security.Cryptography.X509Certificates.X509Certificate2UI System.Security.Cryptography.X509Certificates.X509SelectionFlag",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.windows.extensions/10.0.14/icon",
            versions = listOf(PackageVersionDto("4.6.0"), PackageVersionDto("4.7.0"), PackageVersionDto("5.0.0"), PackageVersionDto("6.0.0"), PackageVersionDto("7.0.0"), PackageVersionDto("8.0.0")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "System.Memory.Data",
            version = "10.0.14",
            description = "A lightweight abstraction for a payload of bytes. Provides methods for converting between strings, streams, JSON, and bytes.  Commonly Used Types: System.BinaryData",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/system.memory.data/10.0.14/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.0.1"), PackageVersionDto("1.0.2"), PackageVersionDto("6.0.0"), PackageVersionDto("6.0.1"), PackageVersionDto("7.0.0")),
            dependencies = listOf()
        ),
        PackageDto(
            id = "Microsoft.Extensions.Diagnostics.Abstractions",
            version = "10.0.14",
            description = "Diagnostic abstractions for Microsoft.Extensions.Diagnostics.  Commonly Used Types: Microsoft.Extensions.Diagnostics.Metrics.IMetricsBuilder Microsoft.Extensions.Diagnostics.Metrics.IMetricsListener Microsoft.Extensions.Diagnostics.Metrics.InstrumentRule Microsoft.Extensions.Diagnostics.Metrics.MeterScope Microsoft.Extensions.Diagnostics.Metrics.MetricsBuilderExtensions Microsoft.Extensions.Diagnostics.Metrics.MetricsOptions",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/microsoft.extensions.diagnostics.abstractions/10.0.14/icon",
            versions = listOf(PackageVersionDto("8.0.0"), PackageVersionDto("8.0.1"), PackageVersionDto("9.0.0"), PackageVersionDto("9.0.1"), PackageVersionDto("9.0.2"), PackageVersionDto("9.0.3")),
            dependencies = listOf("Microsoft.Extensions.DependencyInjection")
        ),
        PackageDto(
            id = "Azure.Identity",
            version = "1.21.0",
            description = "Provides APIs for authenticating to Microsoft Entra ID",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/azure.identity/1.21.0/icon",
            versions = listOf(PackageVersionDto("1.0.0"), PackageVersionDto("1.1.0"), PackageVersionDto("1.1.1"), PackageVersionDto("1.2.1"), PackageVersionDto("1.2.2"), PackageVersionDto("1.2.3")),
            dependencies = listOf("Azure.Core", "System.Text.Json")
        ),
        PackageDto(
            id = "AWSSDK.Core",
            version = "4.0.102.18",
            description = "The Amazon Web Services SDK for .NET - Core Runtime",
            iconUrl = "https://api.nuget.org/v3-flatcontainer/awssdk.core/4.0.102.18/icon",
            versions = listOf(PackageVersionDto("3.1.0"), PackageVersionDto("3.1.0.1"), PackageVersionDto("3.1.0.2"), PackageVersionDto("3.1.1"), PackageVersionDto("3.1.1.1"), PackageVersionDto("3.1.2")),
            dependencies = listOf()
        ),
    )

    override suspend fun getPackages(query: String): List<PackageDto> {
        delay(300)
        if (query.isBlank()) return packages
        return packages.filter {
            it.id.contains(query, ignoreCase = true) ||
                    (it.description?.contains(query, ignoreCase = true) == true)
        }
    }

    override suspend fun getPackageDetail(id: String): PackageDto? {
        delay(200)
        return packages.find { it.id.equals(id, ignoreCase = true) }
    }
}
