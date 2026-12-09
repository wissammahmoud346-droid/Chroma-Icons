package com.chroma.icons.exporter

import android.content.ContentResolver
import android.graphics.Bitmap
import android.net.Uri
import com.chroma.icons.data.InstalledApp
import com.chroma.icons.processing.IconRenderer
import java.io.BufferedOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object IconPackExporter {
    fun export(resolver: ContentResolver, destination: Uri, apps: List<InstalledApp>, background: Int, tint: Int?) {
        resolver.openOutputStream(destination)?.use { raw ->
            ZipOutputStream(BufferedOutputStream(raw)).use { zip ->
                val mapping = StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n")
                apps.forEachIndexed { index, app ->
                    val id = "app_${index}_${app.packageName.replace(Regex("[^A-Za-z0-9_]"), "_")}".take(90)
                    val bitmap = IconRenderer.render(app.icon, background, tint)
                    zip.putNextEntry(ZipEntry("icons/$id.png"))
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, zip)
                    zip.closeEntry()
                    bitmap.recycle()
                    val component = "ComponentInfo{${app.packageName}/${app.activityName}}"
                    mapping.append("  <item component=\"").append(xml(component)).append("\" drawable=\"").append(id).append("\" />\n")
                }
                mapping.append("</resources>\n")
                zip.putNextEntry(ZipEntry("appfilter.xml")); zip.write(mapping.toString().toByteArray()); zip.closeEntry()
                zip.putNextEntry(ZipEntry("README.txt"))
                zip.write("Chroma Icons export: PNG icon images and conventional launcher appfilter.xml. This is not an installable APK and Samsung Theme Park compatibility is not certified.\n".toByteArray())
                zip.closeEntry()
            }
        } ?: error("تعذر فتح ملف التصدير للكتابة")
    }
    private fun xml(value: String) = value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;")
}
