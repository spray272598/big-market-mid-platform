#!/bin/bash
# 启动 mid-platform 本地基础设施
# 用法: sh start.sh
docker-compose -f docker-compose-environment.yml up -d
