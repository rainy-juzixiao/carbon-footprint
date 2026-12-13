import request from '@/utils/request'

// 查询社区投稿列表
export function listPost(query) {
  return request({
    url: '/community/post/list',
    method: 'get',
    params: query
  })
}

// 查询社区投稿详细
export function getPost(id) {
  return request({
    url: '/community/post/' + id,
    method: 'get'
  })
}

// 新增社区投稿
export function addPost(data) {
  return request({
    url: '/community/post',
    method: 'post',
    data: data
  })
}

// 修改社区投稿
export function updatePost(data) {
  return request({
    url: '/community/post',
    method: 'put',
    data: data
  })
}

// 删除社区投稿
export function delPost(id) {
  return request({
    url: '/community/post/' + id,
    method: 'delete'
  })
}

// 导出社区投稿
export function exportPost(query) {
  return request({
    url: '/community/post/export',
    method: 'get',
    params: query
  })
}