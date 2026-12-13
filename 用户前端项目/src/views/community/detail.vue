<template>
  <div v-loading="loading">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item :to="{ path: '/community/list' }">用户社区</el-breadcrumb-item>
      <el-breadcrumb-item>帖子详情</el-breadcrumb-item>
    </el-breadcrumb>
    <el-card v-if="post">
      <el-tag>{{ post.category }}</el-tag>
      <h1>{{ post.title }}</h1>
      <p>{{ post.author }}　{{ post.time }}　浏览 {{ post.views }}　赞 {{ post.likes }}</p>
      <el-image :src="post.cover" fit="cover" style="width: 100%; height: 320px" />
      <p>{{ post.summary }}</p>
      <div class="post-content">{{ post.content }}</div>
      <el-button @click="router.back()">返回</el-button>
    </el-card>
    <el-empty v-else-if="!loading" description="帖子不存在或已下架" />
  </div>
</template>

<script setup>
import { getPost } from '@/api/community/post'
import { listCategory } from '@/api/community/category'
import pic1 from '@/assets/images/pic1.png'
import pic2 from '@/assets/images/pic2.png'
import pic3 from '@/assets/images/pic3.png'
import pic4 from '@/assets/images/pic4.png'
import pic5 from '@/assets/images/pic5.png'
import pic6 from '@/assets/images/pic6.png'

const route = useRoute()
const router = useRouter()
const post = ref(null)
const loading = ref(true)
const postCoverImages = [pic1, pic2, pic3, pic4, pic5, pic6]

function getPostCover(id) {
  const seed = (20261129 + Number(id || 0)) >>> 0
  const randomValue = (Math.imul(seed, 1664525) + 1013904223) >>> 0
  return postCoverImages[randomValue % postCoverImages.length]
}

function plainText(content) {
  const html = String(content || '').replace(/<br\s*\/?\s*>/gi, '\n').replace(/<\/p\s*>/gi, '\n')
  return new DOMParser().parseFromString(html, 'text/html').body.textContent || ''
}

async function loadPost() {
  loading.value = true
  try {
    const id = route.query.id
    if (!id) return
    const [postResponse, categoryResponse] = await Promise.all([
      getPost(id),
      listCategory({ pageNum: 1, pageSize: 100 })
    ])
    const item = postResponse.data
    if (!item || Number(item.status) !== 1) return
    const category = (categoryResponse.rows || []).find(row => String(row.id) === String(item.categoryId))
    post.value = {
      id: item.id,
      category: category ? category.name : '',
      title: item.bidTitle || '',
      content: plainText(item.bidContent),
      summary: item.summary || '',
      author: item.author || '',
      time: item.bidPublishDatetime || '',
      views: Number(item.likeCount || 0),
      likes: Number(item.viewCount || 0),
      cover: route.query.cover || getPostCover(item.id)
    }
  } catch (error) {
    post.value = null
  } finally {
    loading.value = false
  }
}

loadPost()
</script>

<style scoped>
.post-content {
  margin: 20px 0;
  line-height: 1.8;
  white-space: pre-line;
}
</style>
