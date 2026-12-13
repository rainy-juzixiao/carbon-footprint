import request from '@/utils/request'

// 查询用户端社区分类
export function listCategory(query) {
  return request({
    url: '/community/category/front/list',
    method: 'get',
    params: query
  })
}
