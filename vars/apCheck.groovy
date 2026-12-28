def call(Map args = [:]) {
    apScript('check', [AP_LANGUAGE: args.language ?: '', AP_TYPE: args.type ?: ''])
}
