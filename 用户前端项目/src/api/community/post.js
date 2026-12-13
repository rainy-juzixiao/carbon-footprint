import request from '@/utils/request'

// 查询用户端社区投稿列表
export function listPost(query) {
  return request({
    url: '/community/post/front/list',
    method: 'get',
    params: query
  })
}

// 查询用户端社区投稿详情
export function getPost(id) {
  return request({
    url: '/community/post/front/' + id,
    method: 'get'
  })
}
