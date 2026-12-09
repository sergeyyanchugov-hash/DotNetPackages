package com.example.dotnetpackages.data.repository

import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.data.model.PackagePage

interface PackageRepository {
    suspend fun getPackages(query: String, offset: Int = 0): PackagePage
    suspend fun getPackageDetail(id: String): PackageDetail?
}
