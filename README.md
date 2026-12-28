# ci-jenkins

A Jenkins shared library: one `apPipeline` call, or a step for each part of the pipeline.

## Use

```groovy
library identifier: 'ci-jenkins@v1',
        retriever: modernSCM([$class: 'GitSCMSource',
                              remote: 'https://github.com/actionplatform/ci-jenkins.git'])

apPipeline(image: 'python:3.14', language: 'python')
```

`language` picks what setup and check run; without it they do nothing. `type: 'docs'` builds the MkDocs site instead of the checks of the language. `apSetup`, `apCheck` and `apPublish` take `language` too, and `apCheck` takes `type`. The Jenkinsfile of a generated app carries both values.
