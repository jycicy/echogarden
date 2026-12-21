FROM node:22-alpine

WORKDIR /app
ENV NODE_ENV=production

# 只拷贝本地已构建好的打包产物，防止在服务器进行吃内存的编译
COPY --chown=node:node .output/ .output/

USER node
EXPOSE 3000

# 限制 V8 老生代堆上限，匹配 200M 容器内存限额
CMD ["node", "--max-old-space-size=160", ".output/server/index.mjs"]
