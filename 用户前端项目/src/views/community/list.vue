<template>
  <div>
    <el-breadcrumb separator="/">
      <el-breadcrumb-item>首页</el-breadcrumb-item>
      <el-breadcrumb-item>用户社区</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="16" style="margin-top: 24px">
      <el-col :span="7">
        <DraggablePanel label="社区分类">
          <el-menu :default-active="category" @select="category = $event">
            <el-menu-item v-for="item in categories" :key="item.name" :index="item.name">
              <svg-icon v-if="item.icon" :icon-class="item.icon" />
              <span>{{ item.name }}</span>
            </el-menu-item>
          </el-menu>
        </DraggablePanel>
      </el-col>

      <el-col :span="10">
        <DraggablePanel label="用户社区" :auto-hide="true" v-loading="loading">
          <el-tabs v-model="order">
            <el-tab-pane label="推荐" name="recommend" />
            <el-tab-pane label="最新" name="latest" />
          </el-tabs>
          <el-input v-model="keyword" placeholder="搜索帖子" clearable @keyup.enter="search">
            <template #append><el-button @click="search">搜索</el-button></template>
          </el-input>
          <el-empty v-if="!loading && !visiblePosts.length" description="暂无帖子" />
          <el-card v-for="post in visiblePosts" :key="post.id" shadow="hover" style="margin-top: 12px; cursor: pointer"
            @click="openPost(post)">
            <el-tag size="small">{{ post.category }}</el-tag>
            <el-row :gutter="12" style="margin-top: 8px">
              <el-col :span="18">
                <h3 style="margin: 0 0 8px">{{ post.title }}</h3>
                <p>{{ post.summary }}</p>
                <small>{{ post.author }}　{{ post.time }}　浏览 {{ post.views }}　赞 {{ post.likes }}</small>
              </el-col>
              <el-col :span="6">
                <el-image :src="post.cover" fit="cover" style="width: 100%; height: 76px" />
              </el-col>
            </el-row>
          </el-card>
        </DraggablePanel>
      </el-col>

      <el-col :span="7">
        <DraggablePanel label="热门文章">
          <el-button v-for="(post, index) in popularPosts" :key="post.id" text
            style="display: flex; width: 100%; justify-content: flex-start; white-space: normal; text-align: left"
            @click="openPost(post)">
            <el-tag size="small" :type="index < 3 ? 'warning' : 'info'">top{{ index + 1 }}</el-tag>
            <span style="margin-left: 8px">{{ post.title }}</span>
          </el-button>
        </DraggablePanel>
      </el-col>
    </el-row>

    <div ref="floatTarget" :style="floatStyle" @contextmenu.prevent.stop="lockScreen">
      <el-button circle type="primary" aria-label="右键锁定屏幕" style="width: 40px; height: 40px; cursor: grab">
        <el-icon><Lock /></el-icon>
      </el-button>
    </div>

    <div v-if="locked" style="position: fixed; inset: 0; z-index: 100; background: #102a43" @contextmenu.prevent>
      <el-image :src="lockImage" fit="cover" style="width: 100%; height: 100%" />
    </div>
  </div>
</template>

<script setup>
import { onKeyStroke, useDraggable } from '@vueuse/core'
import { Lock } from '@element-plus/icons-vue'
import DraggablePanel from './components/DraggablePanel.vue'
import { listCategory } from '@/api/community/category'
import { listPost } from '@/api/community/post'
import pic1 from '@/assets/images/pic1.png'
import pic2 from '@/assets/images/pic2.png'
import pic3 from '@/assets/images/pic3.png'
import pic4 from '@/assets/images/pic4.png'
import pic5 from '@/assets/images/pic5.png'
import pic6 from '@/assets/images/pic6.png'
import picCover from '@/assets/images/pic-cover.png'

const router = useRouter()
const categories = ref([])
const posts = ref([])
const category = ref('发现')
const order = ref('recommend')
const keyword = ref('')
const submittedKeyword = ref('')
const loading = ref(false)
const locked = ref(false)
const postCoverImages = [pic1, pic2, pic3, pic4, pic5, pic6]
const lockImage = picCover

function getPostCover(id) {
  const seed = (20261129 + Number(id || 0)) >>> 0
  const randomValue = (Math.imul(seed, 1664525) + 1013904223) >>> 0
  return postCoverImages[randomValue % postCoverImages.length]
}

const visiblePosts = computed(() => {
  const word = submittedKeyword.value.trim().toLowerCase()
  return posts.value
    .filter(post => (category.value === '发现' || post.category === category.value)
      && (!word || `${post.title}${post.summary}${post.author}`.toLowerCase().includes(word)))
    .sort((a, b) => order.value === 'latest'
      ? new Date(b.time || 0) - new Date(a.time || 0)
      : b.views - a.views)
})
const popularPosts = computed(() => [...posts.value].sort((a, b) => b.views - a.views).slice(0, 10))

async function loadCommunity() {
  loading.value = true
  try {
    const [categoryResponse, postResponse] = await Promise.all([
      listCategory({ pageNum: 1, pageSize: 100 }),
      listPost({ pageNum: 1, pageSize: 100 })
    ])
    categories.value = (categoryResponse.rows || []).sort((a, b) => Number(a.id) - Number(b.id))
    const categoryNames = new Map(categories.value.map(item => [String(item.id), item.name]))
    posts.value = (postResponse.rows || []).filter(item => Number(item.status) === 1);
  } catch (error) {
    categories.value = []
    posts.value = []
  } finally {
    loading.value = false
  }
}

const floatTarget = ref(null)
const { x: floatX, y: floatY } = useDraggable(floatTarget, {
  initialValue: { x: Math.max(0, window.innerWidth - 64), y: Math.max(0, window.innerHeight - 64) },
  preventDefault: true
})
const floatStyle = computed(() => ({
  position: 'fixed', left: `${floatX.value}px`, top: `${floatY.value}px`, zIndex: 60,
  width: '40px', height: '40px', touchAction: 'none', cursor: 'grab'
}))
onKeyStroke('Escape', event => {
  if (!locked.value) return
  event.preventDefault()
  locked.value = false
})

function lockScreen() {
  locked.value = true
}

function search() {
  submittedKeyword.value = keyword.value
}

function openPost(post) {
  router.push({ path: '/community/detail', query: { id: post.id, cover: post.cover } })
}

loadCommunity()
</script>
