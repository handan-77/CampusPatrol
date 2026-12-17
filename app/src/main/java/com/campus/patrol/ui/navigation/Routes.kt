package com.campus.patrol.ui.navigation

/**
 * 八个页面的路由表。新增页面时在这里登记，NavHost 与首页入口都引用它，避免手写错字符串。
 */
object Routes {
    const val HOME = "home"
    const val QUERY = "query"
    /** 从首页“巡检表单”入口进入的选设备页，与普通设备查询共用界面但带引导 */
    const val QUERY_PICK = "query_pick"
    const val HISTORY = "history"
    const val TRACK = "track"
    const val STATS = "stats"
    const val SETTINGS = "settings"

    /** 巡检表单：需要带上设备 ID，由查询页跳转过来 */
    const val FORM = "form/{deviceId}"
    fun form(deviceId: String) = "form/$deviceId"

    /** 记录详情：需要带上巡检记录 ID，由历史页跳转过来 */
    const val DETAIL = "detail/{id}"
    fun detail(id: Long) = "detail/$id"
}
