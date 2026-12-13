import request from '@/utils/request'

// 查询社区分类列表
export function listCategory(query) {
  return request({
    url: '/community/category/list',
    method: 'get',
    params: query
  })
}

// 查询社区分类详细
export function getCategory(id) {
  return request({
    url: '/community/category/' + id,
    method: 'get'
  })
}

// 新增社区分类
export function addCategory(data) {
  return request({
    url: '/community/category',
    method: 'post',
    data: data
  })
}

// 修改社区分类
export function updateCategory(data) {
  return request({
    url: '/community/category',
    method: 'put',
    data: data
  })
}

// 删除社区分类
export function delCategory(id) {
  return request({
    url: '/community/category/' + id,
    method: 'delete'
  })
}

// 导出社区分类
export function exportCategory(query) {
  return request({
    url: '/community/category/export',
    method: 'get',
    params: query
  })
}