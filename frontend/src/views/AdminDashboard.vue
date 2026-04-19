<template>
  <div class="admin-dashboard">

    <header class="admin-header">
      <div class="header-left">
        <h1>非遗文化管理系统</h1>
      </div>
      <div class="header-right">
        <span class="user-info">{{ user?.nickname || user?.username }}</span>
        <button class="logout-btn" @click="handleLogout">退出登录</button>
      </div>
    </header>


    <aside class="admin-sidebar">
      <nav class="sidebar-nav">
        <button
          v-for="item in menuItems"
          :key="item.key"
          :class="['nav-item', { active: currentMenu === item.key }]"
          @click="handleMenuClick(item)"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span>{{ item.label }}</span>
          <span v-if="item.badge" class="badge">{{ item.badge }}</span>
        </button>
      </nav>
    </aside>


    <main class="admin-main">
      <!-- 非遗项目列表 -->
      <div v-if="currentMenu === 'heritage'" class="content-section">
        <div class="content-header">
          <h2>非遗项目管理</h2>
          <div class="header-actions">
            <input 
              v-model="heritageKeyword" 
              type="text" 
              placeholder="搜索非遗项目..."
              @keyup.enter="searchHeritage"
            >
            <button class="search-btn" @click="searchHeritage">搜索</button>
            <button class="action-btn" @click="$router.push('/admin/import')">数据导入</button>
          </div>
        </div>

        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>名称</th>
                <th>类别</th>
                <th>级别</th>
                <th>申报地区</th>
                <th>保护单位</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in heritageList" :key="item.id">
                <td>{{ item.id }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.category }}</td>
                <td>{{ item.level }}</td>
                <td>{{ item.declarationArea }}</td>
                <td>{{ item.protectUnit }}</td>
                <td>
                  <button class="edit-btn" @click="editHeritage(item)">编辑</button>
                  <button class="delete-btn" @click="deleteHeritage(item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>


        <div class="pagination">
          <button 
            :disabled="heritagePage === 1" 
            @click="heritagePage--"
            class="page-btn"
          >上一页</button>
          <span class="page-info">{{ heritagePage }} / {{ heritageTotalPages }}</span>
          <button 
            :disabled="heritagePage >= heritageTotalPages" 
            @click="heritagePage++"
            class="page-btn"
          >下一页</button>
        </div>
      </div>


      <div v-if="currentMenu === 'inheritor'" class="content-section">
        <div class="content-header">
          <h2>传承人管理</h2>
          <div class="header-actions">
            <input 
              v-model="inheritorKeyword" 
              type="text" 
              placeholder="搜索传承人..."
              @keyup.enter="searchInheritor"
            >
            <button class="search-btn" @click="searchInheritor">搜索</button>
          </div>
        </div>

        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>姓名</th>
                <th>性别</th>
                <th>民族</th>
                <th>类别</th>
                <th>项目名称</th>
                <th>申报地区</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in inheritorList" :key="item.id">
                <td>{{ item.id }}</td>
                <td>{{ item.name }}</td>
                <td>{{ item.gender }}</td>
                <td>{{ item.nation }}</td>
                <td>{{ item.category }}</td>
                <td>{{ item.projectName }}</td>
                <td>{{ item.declarationArea }}</td>
                <td>
                  <button class="edit-btn" @click="editInheritor(item)">编辑</button>
                  <button class="delete-btn" @click="deleteInheritor(item.id)">删除</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>


        <div class="pagination">
          <button
            :disabled="inheritorPage === 1"
            @click="inheritorPage--"
            class="page-btn"
          >上一页</button>
          <span class="page-info">{{ inheritorPage }} / {{ inheritorTotalPages }}</span>
          <button
            :disabled="inheritorPage >= inheritorTotalPages"
            @click="inheritorPage++"
            class="page-btn"
          >下一页</button>
        </div>
      </div>


      <div v-if="currentMenu === 'commentReview'" class="content-section">
        <div class="content-header">
          <h2>评论审核管理</h2>
          <div class="header-actions">
            <select v-model="reviewFilter" class="filter-select">
              <option value="pending">待审核</option>
              <option value="approved">已通过</option>
              <option value="rejected">已拒绝</option>
              <option value="all">全部</option>
            </select>
            <button class="action-btn" @click="loadPendingComments">刷新</button>
          </div>
        </div>

        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>非遗项目</th>
                <th>用户</th>
                <th>评论内容</th>
                <th>AI审核结果</th>
                <th>状态</th>
                <th>提交时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in filteredComments" :key="item.id">
                <td>{{ item.id }}</td>
                <td>{{ item.heritageName || '未知' }}</td>
                <td>{{ item.nickname }}<br><small>{{ item.identity || '-' }}</small></td>
                <td class="comment-content">{{ item.content }}</td>
                <td>
                  <span :class="['ai-result', { flagged: item.aiFlagged }]">
                    {{ item.aiResult || '未审核' }}
                  </span>
                </td>
                <td>
                  <span :class="['status-badge', `status-${item.status}`]">
                    {{ formatStatus(item.status) }}
                  </span>
                </td>
                <td>{{ formatTime(item.createTime) }}</td>
                <td>
                  <template v-if="item.status === 0">
                    <button class="approve-btn" @click="reviewComment(item, 'approve')">通过</button>
                    <button class="reject-btn" @click="reviewComment(item, 'reject')">拒绝</button>
                  </template>
                  <template v-else>
                    <small>{{ item.reviewer || '-' }}</small><br>
                    <small>{{ formatTime(item.reviewTime) }}</small>
                    <template v-if="item.rejectReason">
                      <br><small class="reject-reason">原因: {{ item.rejectReason }}</small>
                    </template>
                  </template>
                </td>
              </tr>
              <tr v-if="filteredComments.length === 0">
                <td colspan="8" class="empty-cell">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <!-- 已发布评论管理 -->
      <div v-if="currentMenu === 'publishedComments'" class="content-section">
        <div class="content-header">
          <h2>已发布评论管理</h2>
          <div class="header-actions">
            <input
              v-model="publishedFilter.keyword"
              type="text"
              placeholder="搜索评论内容/用户/非遗..."
            >
            <select v-model="publishedFilter.category">
              <option value="">全部分类</option>
              <option value="传统音乐">传统音乐</option>
              <option value="传统舞蹈">传统舞蹈</option>
              <option value="传统戏剧">传统戏剧</option>
              <option value="传统美术">传统美术</option>
              <option value="传统技艺">传统技艺</option>
              <option value="传统医药">传统医药</option>
              <option value="民俗">民俗</option>
            </select>
            <select v-model="publishedFilter.level">
              <option value="">全部级别</option>
              <option value="国家级">国家级</option>
              <option value="省级">省级</option>
              <option value="市级">市级</option>
              <option value="县级">县级</option>
            </select>
            <button class="action-btn" @click="loadPublishedComments">刷新</button>
          </div>
        </div>

        <div class="data-table">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>非遗项目</th>
                <th>用户</th>
                <th>评论内容</th>
                <th>点赞数</th>
                <th>发布时间</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in filteredPublishedComments" :key="item.id">
                <td>{{ item.id }}</td>
                <td>{{ item.heritageName || '未知' }}<br><small>{{ item.heritageLevel }}</small></td>
                <td>{{ item.nickname }}<br><small>{{ item.identity || '-' }}</small></td>
                <td class="comment-content">{{ item.content }}</td>
                <td>{{ item.likeCount || 0 }}</td>
                <td>{{ formatTime(item.createTime) }}</td>
                <td>
                  <button class="edit-btn" @click="editComment(item)">编辑</button>
                  <button class="delete-btn" @click="deleteComment(item)">删除</button>
                </td>
              </tr>
              <tr v-if="filteredPublishedComments.length === 0">
                <td colspan="7" class="empty-cell">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>

    <!-- 编辑评论弹窗 -->
    <div v-if="showEditCommentModal" class="modal-overlay" @click.self="showEditCommentModal = false">
      <div class="modal-content modal-small">
        <div class="modal-header">
          <h3>编辑评论</h3>
          <button class="close-btn" @click="showEditCommentModal = false">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>非遗项目</label>
            <input v-model="editingComment.heritageName" type="text" disabled>
          </div>
          <div class="form-group">
            <label>用户</label>
            <input v-model="editingComment.nickname" type="text" disabled>
          </div>
          <div class="form-group">
            <label>评论内容</label>
            <textarea v-model="editingComment.content" rows="6"></textarea>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showEditCommentModal = false">取消</button>
          <button class="confirm-btn" @click="saveCommentEdit">保存</button>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEditModal" class="modal-overlay" @click.self="showEditModal = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ isEditingHeritage ? '编辑非遗项目' : '编辑传承人' }}</h3>
          <button class="close-btn" @click="showEditModal = false">×</button>
        </div>
        <div class="modal-body">
          <!-- 非遗项目编辑表单 -->
          <div v-if="isEditingHeritage" class="edit-form">
            <div class="form-group">
              <label>ID</label>
              <input v-model="editData.id" type="number" disabled>
            </div>
            <div class="form-group">
              <label>名称</label>
              <input v-model="editData.name" type="text">
            </div>
            <div class="form-group">
              <label>类别</label>
              <input v-model="editData.category" type="text">
            </div>
            <div class="form-group">
              <label>级别</label>
              <select v-model="editData.level">
                <option value="国家级">国家级</option>
                <option value="省级">省级</option>
                <option value="市级">市级</option>
                <option value="县级">县级</option>
              </select>
            </div>
            <div class="form-group">
              <label>批次号</label>
              <input v-model="editData.batchNo" type="text">
            </div>
            <div class="form-group">
              <label>申报地区</label>
              <input v-model="editData.declarationArea" type="text">
            </div>
            <div class="form-group">
              <label>保护单位</label>
              <input v-model="editData.protectUnit" type="text">
            </div>
            <div class="form-group">
              <label>简介</label>
              <textarea v-model="editData.description" rows="4"></textarea>
            </div>
            <div class="form-group">
              <label>历史沿革</label>
              <textarea v-model="editData.history" rows="3"></textarea>
            </div>
            <div class="form-group">
              <label>传承谱系</label>
              <textarea v-model="editData.inheritance" rows="3"></textarea>
            </div>
            <div class="form-group">
              <label>封面图片</label>
              <input v-model="editData.coverImage" type="text" placeholder="图片URL">
            </div>
            <div class="form-group">
              <label>图集</label>
              <textarea v-model="editData.gallery" rows="3" placeholder="多个URL用逗号分隔"></textarea>
            </div>
            <div class="form-group">
              <label>视频链接</label>
              <input v-model="editData.videoUrl" type="text" placeholder="视频URL">
            </div>
          </div>

          <!-- 传承人编辑表单 -->
          <div v-else class="edit-form">
            <div class="form-group">
              <label>ID</label>
              <input v-model="editData.id" type="number" disabled>
            </div>
            <div class="form-group">
              <label>非遗项目ID</label>
              <input v-model="editData.heritageId" type="number">
            </div>
            <div class="form-group">
              <label>姓名</label>
              <input v-model="editData.name" type="text">
            </div>
            <div class="form-group">
              <label>性别</label>
              <select v-model="editData.gender">
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
            <div class="form-group">
              <label>民族</label>
              <input v-model="editData.nation" type="text">
            </div>
            <div class="form-group">
              <label>出生年份</label>
              <input v-model="editData.birthYear" type="number">
            </div>
            <div class="form-group">
              <label>职称/头衔</label>
              <input v-model="editData.title" type="text">
            </div>
            <div class="form-group">
              <label>类别</label>
              <input v-model="editData.category" type="text">
            </div>
            <div class="form-group">
              <label>项目编码</label>
              <input v-model="editData.projectCode" type="text">
            </div>
            <div class="form-group">
              <label>项目名称</label>
              <input v-model="editData.projectName" type="text">
            </div>
            <div class="form-group">
              <label>发布时间</label>
              <input v-model="editData.publishTime" type="text">
            </div>
            <div class="form-group">
              <label>申报地区</label>
              <input v-model="editData.declarationArea" type="text">
            </div>
            <div class="form-group">
              <label>申报单位</label>
              <input v-model="editData.declarationUnit" type="text">
            </div>
            <div class="form-group">
              <label>简介</label>
              <textarea v-model="editData.description" rows="4"></textarea>
            </div>
            <div class="form-group">
              <label>照片URL</label>
              <input v-model="editData.photoUrl" type="text">
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="showEditModal = false">取消</button>
          <button class="confirm-btn" @click="saveEdit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import adminApi from '../api/admin'

const router = useRouter()
const user = ref(null)
const currentMenu = ref('heritage')

// 菜单项
const menuItems = computed(() => [
  { key: 'heritage', label: '非遗项目管理', icon: '📋' },
  { key: 'inheritor', label: '传承人管理', icon: '👥' },
  { key: 'commentReview', label: '评论审核', icon: '📝', badge: pendingCount.value },
  { key: 'publishedComments', label: '已发布评论', icon: '💬' }
])

// 菜单点击处理
const handleMenuClick = (item) => {
  currentMenu.value = item.key
  if (item.key === 'commentReview') {
    loadPendingComments()
  } else if (item.key === 'publishedComments') {
    loadPublishedComments()
  }
}

// 非遗项目
const heritageList = ref([])
const heritageKeyword = ref('')
const heritagePage = ref(1)
const heritagePageSize = ref(10)
const heritageTotal = ref(0)
const heritageTotalPages = computed(() => Math.ceil(heritageTotal.value / heritagePageSize.value))

// 传承人
const inheritorList = ref([])
const inheritorKeyword = ref('')
const inheritorPage = ref(1)
const inheritorPageSize = ref(10)
const inheritorTotal = ref(0)
const inheritorTotalPages = computed(() => Math.ceil(inheritorTotal.value / inheritorPageSize.value))

// 评论审核
const pendingCount = ref(0)
const pendingComments = ref([])
const reviewFilter = ref('pending') // pending, approved, rejected, all

// 已发布评论
const publishedComments = ref([])
const publishedFilter = ref({ keyword: '', category: '', level: '' })
const showEditCommentModal = ref(false)
const editingComment = ref({})

// 编辑弹窗
const showEditModal = ref(false)
const isEditingHeritage = ref(true)
const editData = ref({})

// 加载非遗列表
const loadHeritageList = async () => {
  console.log('=== 加载非遗列表 ===')

  try {
    const res = await adminApi.getHeritageList({
      page: heritagePage.value,
      pageSize: heritagePageSize.value,
      keyword: heritageKeyword.value || undefined
    })

    console.log('非遗列表响应:', res.data)

    if (res.data.code === 200) {
      heritageList.value = res.data.data.list
      heritageTotal.value = res.data.data.total
      console.log('非遗列表加载成功,共', res.data.data.total, '条数据')
    } else {
      console.error('非遗列表加载失败:', res.data.message)
    }
  } catch (error) {
    console.error('=== 加载非遗列表错误 ===')
    console.error('错误:', error)
    if (error.response?.status === 401) {
      router.push('/login')
    }
  }
}

// 搜索非遗
const searchHeritage = () => {
  heritagePage.value = 1
  loadHeritageList()
}

// 编辑非遗
const editHeritage = (item) => {
  isEditingHeritage.value = true
  editData.value = { ...item }
  showEditModal.value = true
}

// 删除非遗
const deleteHeritage = async (id) => {
  if (!confirm('确定要删除该非遗项目吗？')) return

  try {
    const res = await adminApi.deleteHeritage(id)
    if (res.data.code === 200) {
      alert('删除成功')
      loadHeritageList()
    } else {
      alert(res.data.message || '删除失败')
    }
  } catch (error) {
    alert('删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载传承人列表
const loadInheritorList = async () => {
  console.log('=== 加载传承人列表 ===')

  try {
    const res = await adminApi.getInheritorList({
      page: inheritorPage.value,
      pageSize: inheritorPageSize.value,
      keyword: inheritorKeyword.value || undefined
    })

    console.log('传承人列表响应:', res.data)

    if (res.data.code === 200) {
      inheritorList.value = res.data.data.list
      inheritorTotal.value = res.data.data.total
      console.log('传承人列表加载成功,共', res.data.data.total, '条数据')
    } else {
      console.error('传承人列表加载失败:', res.data.message)
    }
  } catch (error) {
    console.error('=== 加载传承人列表错误 ===')
    console.error('错误:', error)
    if (error.response?.status === 401) {
      router.push('/login')
    }
  }
}

// 搜索传承人
const searchInheritor = () => {
  inheritorPage.value = 1
  loadInheritorList()
}

// 编辑传承人
const editInheritor = (item) => {
  isEditingHeritage.value = false
  editData.value = { ...item }
  showEditModal.value = true
}

// 删除传承人
const deleteInheritor = async (id) => {
  if (!confirm('确定要删除该传承人吗？')) return

  try {
    const res = await adminApi.deleteInheritor(id)
    if (res.data.code === 200) {
      alert('删除成功')
      loadInheritorList()
    } else {
      alert(res.data.message || '删除失败')
    }
  } catch (error) {
    alert('删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 加载待审核评论数量
const loadPendingCount = async () => {
  try {
    const res = await adminApi.getPendingCount()
    if (res.data.code === 200) {
      pendingCount.value = res.data.data
    }
  } catch (error) {
    console.error('加载待审核数量失败:', error)
  }
}

// 加载待审核评论
const loadPendingComments = async () => {
  try {
    const res = await adminApi.getAllComments()
    if (res.data.code === 200) {
      pendingComments.value = res.data.data
    }
  } catch (error) {
    console.error('加载待审核评论失败:', error)
  }
}

// 审核评论
const reviewComment = async (comment, action) => {
  const reviewer = user.value?.nickname || user.value?.username || '管理员'
  
  if (action === 'reject') {
    const reason = prompt('请输入拒绝原因：')
    if (!reason) return
    
    try {
      const res = await adminApi.reviewComment({
        pendingId: comment.id,
        status: 2,
        reviewer: reviewer,
        rejectReason: reason
      })
      if (res.data.code === 200) {
        alert('评论已拒绝')
        loadPendingComments()
        loadPendingCount()
      }
    } catch (error) {
      alert('操作失败: ' + (error.response?.data?.message || error.message))
    }
  } else if (action === 'approve') {
    try {
      const res = await adminApi.reviewComment({
        pendingId: comment.id,
        status: 1,
        reviewer: reviewer
      })
      if (res.data.code === 200) {
        alert('评论已通过')
        loadPendingComments()
        loadPendingCount()
      }
    } catch (error) {
      alert('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

// 格式化状态
const formatStatus = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 过滤评论
const filteredComments = computed(() => {
  if (reviewFilter.value === 'all') return pendingComments.value
  const statusMap = { pending: 0, approved: 1, rejected: 2 }
  return pendingComments.value.filter(c => c.status === statusMap[reviewFilter.value])
})

// ============ 已发布评论管理 ============

// 加载已发布评论
const loadPublishedComments = async () => {
  try {
    const res = await adminApi.getPublishedComments()
    if (res.data.code === 200) {
      publishedComments.value = res.data.data
    }
  } catch (error) {
    console.error('加载已发布评论失败:', error)
  }
}

// 过滤已发布评论
const filteredPublishedComments = computed(() => {
  let result = publishedComments.value
  if (publishedFilter.value.keyword) {
    const kw = publishedFilter.value.keyword.toLowerCase()
    result = result.filter(c =>
      c.content?.toLowerCase().includes(kw) ||
      c.nickname?.toLowerCase().includes(kw) ||
      c.heritageName?.toLowerCase().includes(kw)
    )
  }
  if (publishedFilter.value.category) {
    result = result.filter(c => c.heritageCategory === publishedFilter.value.category)
  }
  if (publishedFilter.value.level) {
    result = result.filter(c => c.heritageLevel === publishedFilter.value.level)
  }
  return result
})

// 编辑评论
const editComment = (comment) => {
  editingComment.value = { ...comment }
  showEditCommentModal.value = true
}

// 保存评论编辑
const saveCommentEdit = async () => {
  try {
    const res = await adminApi.editPublishedComment(editingComment.value.id, {
      content: editingComment.value.content
    })
    if (res.data.code === 200) {
      alert('评论已修改')
      showEditCommentModal.value = false
      loadPublishedComments()
    } else {
      alert(res.data.message || '修改失败')
    }
  } catch (error) {
    alert('修改失败: ' + (error.response?.data?.message || error.message))
  }
}

// 删除评论
const deleteComment = async (comment) => {
  if (!confirm('确定要删除该评论吗？')) return

  try {
    const res = await adminApi.deletePublishedComment(comment.id)
    if (res.data.code === 200) {
      alert('删除成功')
      loadPublishedComments()
    } else {
      alert(res.data.message || '删除失败')
    }
  } catch (error) {
    alert('删除失败: ' + (error.response?.data?.message || error.message))
  }
}

// 保存编辑
const saveEdit = async () => {
  try {
    let res
    if (isEditingHeritage.value) {
      res = await adminApi.updateHeritage(editData.value)
    } else {
      res = await adminApi.updateInheritor(editData.value)
    }

    if (res.data.code === 200) {
      alert('保存成功')
      showEditModal.value = false
      if (isEditingHeritage.value) {
        loadHeritageList()
      } else {
        loadInheritorList()
      }
    } else {
      alert(res.data.message || '保存失败')
    }
  } catch (error) {
    alert('保存失败: ' + (error.response?.data?.message || error.message))
  }
}

// 退出登录
const handleLogout = async () => {
  try {
    await adminApi.logout()
  } catch (error) {
    console.error('退出登录失败:', error)
  } finally {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
}

// 监听页码变化
watch(heritagePage, () => loadHeritageList())
watch(inheritorPage, () => loadInheritorList())

onMounted(() => {
  console.log('=== AdminDashboard 挂载 ===')
  const userData = localStorage.getItem('user')
  const tokenData = localStorage.getItem('token')
  console.log('用户数据:', userData)
  console.log('Token数据:', tokenData)

  try {
    user.value = JSON.parse(userData)
    console.log('解析后的用户信息:', user.value)
  } catch (e) {
    console.error('解析用户数据失败:', e)
  }

  console.log('开始加载数据...')
  loadHeritageList()
  loadInheritorList()
  loadPendingCount()
})
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: #f5f5f5;
}

.admin-header {
  background: #fff;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  height: 64px;
}

.header-left h1 {
  font-size: 20px;
  margin: 0;
  color: #333;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  color: #666;
  font-size: 14px;
}

.logout-btn {
  padding: 8px 16px;
  background: #dc2626;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.logout-btn:hover {
  background: #b91c1c;
}

.admin-sidebar {
  position: fixed;
  top: 64px;
  left: 0;
  width: 240px;
  height: calc(100vh - 64px);
  background: #fff;
  border-right: 1px solid #e5e7eb;
  overflow-y: auto;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  padding: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
  margin-bottom: 4px;
}

.nav-item:hover {
  background: #f3f4f6;
  color: #dc2626;
}

.nav-item.active {
  background: #dc2626;
  color: white;
}

.nav-icon {
  font-size: 18px;
}

.admin-main {
  margin-left: 240px;
  margin-top: 64px;
  padding: 24px;
  min-height: calc(100vh - 64px);
}

.content-section {
  background: white;
  border-radius: 8px;
  padding: 24px;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.content-header h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.header-actions input {
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  width: 240px;
  font-size: 14px;
}

.search-btn,
.action-btn {
  padding: 8px 16px;
  background: #dc2626;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.search-btn:hover,
.action-btn:hover {
  background: #b91c1c;
}

.data-table {
  overflow-x: auto;
}

.data-table table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.data-table th,
.data-table td {
  padding: 12px;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
}

.data-table th {
  background: #f9fafb;
  font-weight: 600;
  color: #374151;
}

.data-table tbody tr:hover {
  background: #f9fafb;
}

.edit-btn,
.delete-btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 8px;
}

.edit-btn {
  background: #3b82f6;
  color: white;
}

.edit-btn:hover {
  background: #2563eb;
}

.delete-btn {
  background: #dc2626;
  color: white;
}

.delete-btn:hover {
  background: #b91c1c;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.page-btn {
  padding: 8px 16px;
  background: white;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  cursor: pointer;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #999;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 24px;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  font-size: 14px;
}

.form-group textarea {
  resize: vertical;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px 24px;
  border-top: 1px solid #e5e7eb;
}

.cancel-btn,
.confirm-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn {
  background: white;
  border: 1px solid #d1d5db;
  color: #666;
}

.cancel-btn:hover {
  background: #f9fafb;
}

.confirm-btn {
  background: #dc2626;
  color: white;
}

.confirm-btn:hover {
  background: #b91c1c;
}

@media (max-width: 768px) {
  .admin-sidebar {
    display: none;
  }

  .admin-main {
    margin-left: 0;
  }

  .content-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .header-actions {
    flex-direction: column;
    width: 100%;
  }

  .header-actions input {
    width: 100%;
  }
}

/* 评论审核样式 */
.filter-select {
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  font-size: 14px;
}

.comment-content {
  max-width: 200px;
  white-space: pre-wrap;
  word-break: break-all;
}

.ai-result {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #e5e7eb;
  color: #374151;
}

.ai-result.flagged {
  background: #fef3c7;
  color: #92400e;
}

.status-badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-0 {
  background: #fef3c7;
  color: #92400e;
}

.status-1 {
  background: #d1fae5;
  color: #065f46;
}

.status-2 {
  background: #fee2e2;
  color: #991b1b;
}

.approve-btn {
  padding: 6px 12px;
  background: #10b981;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  margin-right: 4px;
}

.approve-btn:hover {
  background: #059669;
}

.reject-btn {
  padding: 6px 12px;
  background: #ef4444;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}

.reject-btn:hover {
  background: #dc2626;
}

.reject-reason {
  color: #dc2626;
}

.empty-cell {
  text-align: center;
  color: #999;
  padding: 40px !important;
}

/* 菜单徽章 */
.nav-item .badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  font-size: 11px;
  background: #ef4444;
  color: white;
  border-radius: 9px;
  margin-left: auto;
}

/* 小弹窗 */
.modal-small {
  max-width: 500px;
}
</style>
