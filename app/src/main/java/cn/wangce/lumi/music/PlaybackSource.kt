package cn.wangce.lumi.music

/*
 * 音源地址策略（解决国内网络从 GitHub Pages 流式播放卡顿）：
 *
 * 实测（校园网 / 家宽中国大陆出口）：ethanwanghaven.github.io 的音源吞吐只有 20~30 KB/s，
 * 而一条 128kbps mp3 本身就要吃 16 KB/s —— 余量几乎为零，网络稍一抖动就 rebuffer。
 * 同一个仓库通过 jsDelivr 的 GitHub 镜像分发，实测 300~540 KB/s（约 15~20 倍），
 * 且支持 HTTP Range（可秒 seek）与边缘强缓存。
 *
 * 策略：CDN 优先、原链兜底。
 * - jsDelivr 对分支（@main）有最长 12 小时的缓存，刚 push 的新歌可能短暂 404，
 *   此时播放器会自动回退到 GitHub Pages 原链（见 MusicPlayerManager 的重试路径）。
 * - 非个人站点的音源地址（用户自建 CDN 等）原样返回，不做改写。
 */
object PlaybackSource {
    private const val PAGES_AUDIO = "https://ethanwanghaven.github.io/audio/"
    private const val JSDELIVR_AUDIO =
        "https://cdn.jsdelivr.net/gh/EthanWangHaven/EthanWangHaven.github.io@main/public/audio/"

    /** 某条音源的全部候选地址（按优先级排列）。 */
    fun candidates(url: String): List<String> {
        if (url.isBlank()) return emptyList()
        if (!url.startsWith(PAGES_AUDIO)) return listOf(url)
        val file = url.removePrefix(PAGES_AUDIO)
        return listOf(JSDELIVR_AUDIO + file, url)
    }

    /** 首选地址：CDN 镜像（非 Pages 地址原样返回）。 */
    fun primary(url: String): String = candidates(url).firstOrNull() ?: url

    /** 兜底地址：GitHub Pages 原链（非 Pages 地址原样返回）。 */
    fun fallback(url: String): String = candidates(url).lastOrNull() ?: url
}