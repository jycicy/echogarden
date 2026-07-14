FROM node:18-alpine

WORKDIR /app

# 只拷贝本地已构建好的打包产物，防止在服务器进行吃内存的编译
COPY .output/ .output/

EXPOSE 3000

# 启动 Nuxt 3 生产 Node 服务
CMD ["node", ".output/server/index.mjs"]
