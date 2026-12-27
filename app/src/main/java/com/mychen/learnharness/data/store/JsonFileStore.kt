package com.mychen.learnharness.data.store

import java.io.File
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * 简单的原子 JSON 文件读写：
 *  - 先写 `*.tmp` 并 fsync，再原子 rename 覆盖主文件；
 *  - 覆盖前把上一版主文件保存为 `*.bak`，主文件损坏时可回退；
 *  - 不持有任何密钥（设置存 SharedPreferences，见 SettingsStorage）。
 */
class JsonFileStore {

    fun readText(file: File): String? = runCatching {
        if (file.isFile) file.readText(Charsets.UTF_8) else null
    }.getOrNull()

    fun backupFile(file: File): File = File(file.parentFile, file.name + ".bak")

    /**
     * 原子写入。
     * @param backupCurrent 是否先把当前主文件复制为 `.bak`（恢复备份时应传 false，避免把坏文件写进备份）。
     */
    fun writeAtomically(file: File, content: String, backupCurrent: Boolean = true) {
        val parent = file.parentFile ?: File(".")
        if (!parent.exists() && !parent.mkdirs() && !parent.isDirectory) {
            throw java.io.IOException("无法创建数据目录：${parent.absolutePath}")
        }
        val tmp = File(parent, file.name + ".tmp")
        FileOutputStream(tmp).use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
            out.fd.sync()
        }
        if (backupCurrent && file.isFile) {
            val backupTmp = File(parent, file.name + ".bak.tmp")
            file.copyTo(backupTmp, overwrite = true)
            moveReplacing(backupTmp, backupFile(file))
        }
        moveReplacing(tmp, file)
    }

    private fun moveReplacing(source: File, target: File) {
        try {
            Files.move(
                source.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
