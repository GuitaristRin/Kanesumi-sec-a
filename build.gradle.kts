plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    // 1.0 冻结公开 API：apiDump 生成各模块 api/*.api 快照并入库，check 时 apiCheck 比对，
    // 公开签名有任何变化都会让构建失败，改 API 必须同时更新快照、在提交里写明原因。
    alias(libs.plugins.binary.compatibility.validator)
}

apiValidation {
    ignoredProjects += "sample"
}
