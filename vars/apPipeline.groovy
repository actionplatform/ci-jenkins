// Declarative wrapper: checkout, setup, check, optional conventional-commit on PRs.
def call(Map args = [:]) {
    pipeline {
        agent { docker { image args.image ?: 'python:3.14' } }
        stages {
            stage('Setup') { steps { apSetup(language: args.language) } }
            stage('Check') { steps { apCheck(language: args.language, type: args.type) } }
            stage('conventional-commit') {
                when { changeRequest() }
                steps { apConventionalCommit() }
            }
            stage('gitflow') {
                when { changeRequest() }
                steps { apGitflow() }
            }
        }
    }
}
