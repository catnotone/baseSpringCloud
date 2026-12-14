# GitLab Omnibus 配置：/etc/gitlab/gitlab.rb
# 部署脚本会把 __SERVER_IP__ 替换成服务器 IP，修改后执行 gitlab-ctl reconfigure
#
# 端口规划：8929 = GitLab 网页和 git http 地址，5055 = 自带镜像仓库
# 80/443 留给 k3s 对外发布业务服务

external_url 'http://__SERVER_IP__:8929'

# 自带容器镜像仓库（HTTP），CI 构建好的镜像推到这里，k3s 从这里拉
registry_external_url 'http://__SERVER_IP__:5055'
registry['enable'] = true

# 15G 内存的服务器需要给 k3s 和业务留空间，按下面瘦身
puma['worker_processes'] = 2
sidekiq['max_concurrency'] = 10
gitlab_rails['env'] = { 'MALLOC_ARENA_MAX' => '2' }

# 用不到的监控组件全部关掉
prometheus_monitoring['enable'] = false
node_exporter['enable'] = false
redis_exporter['enable'] = false
postgres_exporter['enable'] = false
gitlab_exporter['enable'] = false
alertmanager['enable'] = false

# git over ssh 走服务器自带的 sshd（22 端口）
gitlab_rails['gitlab_shell_ssh_port'] = 22
