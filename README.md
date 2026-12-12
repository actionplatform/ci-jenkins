# ci-jenkins

A Jenkins shared library: one `apPipeline` call, or a step for each part of the pipeline.

## Use

```groovy
library identifier: 'ci-jenkins@v1',
        retriever: modernSCM([$class: 'GitSCMSource',
                              remote: 'https://github.com/actionplatform/ci-jenkins.git'])

apPipeline(image: 'python:3.14')
```
