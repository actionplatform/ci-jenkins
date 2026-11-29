<p align="center">
  <img src="https://raw.githubusercontent.com/actionplatform/action-platform/master/docs/assets/icon.svg" alt="Action Platform" width="120">
</p>

<h1 align="center">ci-jenkins</h1>

<p align="center">
  <strong>A Jenkins shared library: one apPipeline call, or a step for each part of the pipeline.</strong>
</p>

<p align="center">
  <a href="https://github.com/actionplatform/ci-jenkins/releases"><img alt="release" src="https://img.shields.io/github/v/release/actionplatform/ci-jenkins?style=flat-square&logo=github&label=release&color=2ea44f"></a>
  <a href="https://github.com/actionplatform/ci-jenkins/actions/workflows/test.yml"><img alt="test" src="https://img.shields.io/github/actions/workflow/status/actionplatform/ci-jenkins/test.yml?branch=main&style=flat-square&logo=githubactions&logoColor=white&label=test"></a>
</p>

---

A Jenkinsfile per repository means a pipeline per repository to keep current. **ci-jenkins** is a Jenkins shared library: one `apPipeline` call for the standard pipeline, or individual steps (`apSetup`, `apCheck`, `apGitflow`, …) for your own. The logic lives in [ci-scripts](https://github.com/actionplatform/ci-scripts), which every step fetches at `v1`; fix it once, move the tag, and every Jenkinsfile picks it up.

## Quickstart

No Jenkins configuration needed — load it from the Jenkinsfile:

```groovy
library identifier: 'ci-jenkins@v1',
        retriever: modernSCM([$class: 'GitSCMSource',
                              remote: 'https://github.com/actionplatform/ci-jenkins.git'])

apPipeline(image: 'python:3.14')
```

Or register it once (Manage Jenkins → Global Pipeline Libraries → name `ci-jenkins`, this repo, default version `v1`) and use `@Library('ci-jenkins@v1') _`.

Needs a Docker-capable agent and a Multibranch job for the PR-only stages. Set `AP_SCRIPTS` (job or global env) to point every step at a fork of ci-scripts.

## What you get

| Step | Does |
|------|------|
| `apSetup(language:)` | dependencies |
| `apCheck(language:)` | lint, format, tests |
| `apConventionalCommit(base:)` | Conventional Commits on the change range |
| `apGitflow(head:, base:)` | branch name and merge target follow git-flow |
| `apRelease(tag:, files:, branch:)` | version bump from tag |
| `apPublish(version:, registry:, language:)` | build + publish a library for the registry (defaults: `AP_VERSION`, `AP_REGISTRY` job parameters) |
| `apPipeline(image:, language:)` | declarative pipeline: setup → check → `conventional-commit` → `gitflow` (PRs) |

## Images per language

Each one runs setup and check in the `Test` workflow of this repository.

| Language | Image |
|----------|-------|
| `python` | `python:3.14` |
| `node` | `node:26` |
| `go` | `golang:1.27` |
| `php` | `composer:2` (its PHP, 8.5 today) or `php:<version>-cli` for a newer version pinned in `.php-version` / composer.json (setup installs Composer, git and unzip) |
| `java` | `maven:3-eclipse-temurin-25`; Gradle builds `gradle:9-jdk25` |
| `kotlin` | `gradle:9-jdk25`; Maven builds `maven:3-eclipse-temurin-25` |
| `rust` | `rust:1` |
| `ruby` | `ruby:4.0` |
| `csharp` | `mcr.microsoft.com/dotnet/sdk:10.0` |
| `elixir` | `elixir:1.20` |
| `swift` | `swift:6.4` (no curl; build a derived image that installs it, the steps fetch scripts with curl) |


## Publish

`apPublish` runs ci-scripts `publish.sh` after `apSetup`. Credentials come from the job environment, usually `withCredentials`: `PYPI_TOKEN`, `NODE_AUTH_TOKEN`, `CARGO_REGISTRY_TOKEN`, `GEM_HOST_API_KEY`, `NUGET_API_KEY`, `HEX_API_KEY`, the sbt-ci-release `SONATYPE_*` / `PGP_*`, or the build's own Maven / Gradle settings. Swift has no registry; go and php need no upload.

```groovy
withCredentials([string(credentialsId: 'pypi-token', variable: 'PYPI_TOKEN')]) {
    apSetup()
    apPublish(version: params.AP_VERSION, registry: params.AP_REGISTRY)
}
```

## Check names the platform requires

The platform requires the checks `gitflow` and `conventional-commit` on pull requests into `main`, `master` and `develop`. `apPipeline` names its pull request stages exactly that; a Jenkinsfile of your own keeps the same stage names around `apGitflow()` and `apConventionalCommit()`.

## Deploy jobs the platform starts

A deploy job of your own (not `apPipeline`) can be started from Action Platform: declare it in `platform.toml` as a target with `run_by = "jenkins"`, `observe = false`, its `job` path and `version_parameter` — the job's string parameter that receives the release tag (`RELEASE_TAG`, say). The platform calls `buildWithParameters` with that parameter alone, follows the build through the queue and its stages, and records the result. The job keeps its own credentials; the platform's Jenkins user needs *Overall/Read* and *Job/Read* + *Job/Build* on that job. The model: [deployments](https://github.com/actionplatform/action-platform/blob/master/docs/concept_deployments.md#dispatched-jenkins-jobs).

## How it fits in Action Platform

[Action Platform](https://github.com/actionplatform/action-platform) generates projects from [templates](https://github.com/actionplatform/templates); with `ci = "jenkins"` the generated `Jenkinsfile` loads this library and calls `apPipeline`. Siblings for other CI systems share the same [ci-scripts](https://github.com/actionplatform/ci-scripts): [ci-github](https://github.com/actionplatform/ci-github), [ci-gitlab](https://github.com/actionplatform/ci-gitlab), [ci-bitbucket](https://github.com/actionplatform/ci-bitbucket).

Tag `vX.Y.Z`; `v1` floats to the latest.


