def call(Map args = [:]) {
    apScript('publish', [AP_VERSION: args.version ?: env.AP_VERSION ?: '', AP_REGISTRY: args.registry ?: env.AP_REGISTRY ?: '', AP_LANGUAGE: args.language ?: ''])
}
