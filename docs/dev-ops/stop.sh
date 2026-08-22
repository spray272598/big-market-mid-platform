#!/bin/bash
# 停止 mid-platform 本地基础设施
# 用法: sh stop.sh
docker-compose -f docker-compose-environment.yml down
