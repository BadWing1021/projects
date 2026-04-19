<!-- src/views/DataImport.vue -->
<template>
  <div class="data-import-page">
    <header class="import-header">
      <button class="back-btn" @click="$router.back()">← 返回首页</button>
      <div class="header-content">
        <h1>数据导入</h1>
        <p class="subtitle">通过Excel表格批量导入非物质文化遗产数据</p>
      </div>
    </header>

    <main class="import-content">
      <!-- 标签页切换 -->
      <div class="tab-container">
        <button 
          v-for="tab in tabs" 
          :key="tab.key"
          :class="['tab-btn', { active: currentTab === tab.key }]"
          @click="switchTab(tab.key)"
        >
          {{ tab.label }}
        </button>
      </div>

      <!-- 上传区域 -->
      <div class="upload-section">
        <div class="upload-area" :class="{ 'drag-over': isDragOver }" 
             @dragover.prevent="handleDragOver"
             @dragleave.prevent="handleDragLeave"
             @drop.prevent="handleDrop"
             @click="triggerFileInput">
          
          <div class="upload-icon">
            <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path>
              <polyline points="14 2 14 8 20 8"></polyline>
              <line x1="12" y1="18" x2="12" y2="12"></line>
              <line x1="9" y1="15" x2="12" y2="18"></line>
              <line x1="15" y1="15" x2="12" y2="18"></line>
            </svg>
          </div>
          <h3>点击或拖拽上传Excel文件</h3>
          <p>支持 .xlsx 和 .xls 格式文件</p>
          <input 
            ref="fileInput" 
            type="file" 
            accept=".xlsx,.xls" 
            @change="handleFileSelect"
            style="display: none"
          >
        </div>

        <!-- 下载模板 -->
        <div class="template-section">
          <h4>下载导入模板</h4>
          <button class="download-btn" @click="downloadTemplate">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
              <polyline points="7 10 12 15 17 10"></polyline>
              <line x1="12" y1="15" x2="12" y2="3"></line>
            </svg>
            下载Excel模板
          </button>
          <p class="template-tip">请按照模板格式填写数据,确保字段名称一致</p>
        </div>
      </div>

      <!-- 数据预览 -->
      <div v-if="previewData.length > 0" class="preview-section">
        <div class="preview-header">
          <h3>数据预览 - {{ currentTab === 'heritage' ? '非遗项目' : '传承人' }}</h3>
          <p class="preview-count">共 {{ previewData.length }} 条数据</p>
        </div>
        
        <div class="preview-table-wrapper">
          <table class="preview-table" v-if="currentTab === 'heritage'">
            <thead>
              <tr>
                <th>序号</th>
                <th>名称</th>
                <th>类别</th>
                <th>类型</th>
                <th>申报地区</th>
                <th>保护单位</th>
                <th>简介</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in previewData" :key="index">
                <td>{{ index + 1 }}</td>
                <td>{{ item.名称 }}</td>
                <td>{{ item.类别 }}</td>
                <td>{{ item.类型 }}</td>
                <td>{{ item.申报地区 }}</td>
                <td>{{ item.保护单位 }}</td>
                <td class="description-cell">{{ item.简介 }}</td>
              </tr>
            </tbody>
          </table>
          <table class="preview-table" v-else>
            <thead>
              <tr>
                <th>序号</th>
                <th>姓名</th>
                <th>性别</th>
                <th>民族</th>
                <th>类别</th>
                <th>项目编号</th>
                <th>项目名称</th>
                <th>公布时间</th>
                <th>申报地区</th>
                <th>申报单位</th>
                <th>简介</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in previewData" :key="index">
                <td>{{ index + 1 }}</td>
                <td>{{ item.姓名 }}</td>
                <td>{{ item.性别 }}</td>
                <td>{{ item.民族 }}</td>
                <td>{{ item.类别 }}</td>
                <td>{{ item.项目编号 }}</td>
                <td>{{ item.项目名称 }}</td>
                <td>{{ item.公布时间 }}</td>
                <td>{{ item.申报地区 }}</td>
                <td>{{ item.申报单位 }}</td>
                <td class="description-cell">{{ item.简介 }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 操作按钮 -->
        <div class="action-buttons">
          <button class="cancel-btn" @click="resetImport">
            取消导入
          </button>
          <button class="import-btn" @click="confirmImport" :disabled="isImporting">
            {{ isImporting ? '导入中...' : '确认导入' }}
          </button>
        </div>
      </div>

      <!-- 导入结果 -->
      <div v-if="importResult" class="result-section">
        <div :class="['result-message', importResult.success ? 'success' : 'error']">
          <div class="result-icon">
            {{ importResult.success ? '✓' : '✕' }}
          </div>
          <h4>{{ importResult.success ? '导入成功' : '导入失败' }}</h4>
          <p>{{ importResult.message }}</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { heritageApi } from '../api/heritage'

const router = useRouter()
const fileInput = ref(null)
const isDragOver = ref(false)
const previewData = ref([])
const isImporting = ref(false)
const importResult = ref(null)

// 标签页配置
const tabs = [
  { key: 'heritage', label: '非遗项目导入' },
  { key: 'inheritor', label: '传承人导入' }
]
const currentTab = ref('heritage')

// 切换标签页
const switchTab = (tabKey) => {
  currentTab.value = tabKey
  resetImport()
}

// 拖拽事件处理
const handleDragOver = (e) => {
  isDragOver.value = true
}

const handleDragLeave = (e) => {
  isDragOver.value = false
}

const handleDrop = (e) => {
  isDragOver.value = false
  const files = e.dataTransfer.files
  if (files.length > 0) {
    processFile(files[0])
  }
}

// 触发文件选择
const triggerFileInput = () => {
  fileInput.value.click()
}

// 文件选择处理
const handleFileSelect = (e) => {
  const files = e.target.files
  if (files.length > 0) {
    processFile(files[0])
  }
}

// 处理Excel文件
const processFile = (file) => {
  const reader = new FileReader()
  
  reader.onload = (e) => {
    try {
      const data = new Uint8Array(e.target.result)
      const workbook = XLSX.read(data, { type: 'array' })
      const firstSheet = workbook.Sheets[workbook.SheetNames[0]]
      const jsonData = XLSX.utils.sheet_to_json(firstSheet, { header: 1 })
      
      if (jsonData.length < 2) {
        alert('Excel文件为空或格式不正确')
        return
      }
      
      // 获取表头
      const headers = jsonData[0]
      
      // 根据当前标签页验证表头
      let expectedHeaders = []
      if (currentTab.value === 'heritage') {
        expectedHeaders = ['名称', '类别', '类型', '申报地区', '保护单位', '简介']
      } else {
        expectedHeaders = ['姓名', '性别', '民族', '类别', '项目编号', '项目名称', '公布时间', '申报地区', '申报单位', '简介']
      }
      
      // 验证表头
      const isValidHeaders = expectedHeaders.every(h => headers.includes(h))
      if (!isValidHeaders) {
        alert(`Excel表头格式不正确,请下载模板并按照格式填写\n需要字段: ${expectedHeaders.join(', ')}`)
        return
      }
      
      // 转换数据
      previewData.value = jsonData.slice(1).map(row => {
        const obj = {}
        headers.forEach((header, index) => {
          obj[header] = row[index] || ''
        })
        return obj
      })
      
      importResult.value = null
      
    } catch (error) {
      console.error('解析Excel文件失败:', error)
      alert('解析Excel文件失败,请检查文件格式')
    }
  }
  
  reader.readAsArrayBuffer(file)
}

// 下载模板
const downloadTemplate = () => {
  let templateData = []
  
  if (currentTab.value === 'heritage') {
    templateData = [
      ['名称', '类别', '类型', '申报地区', '保护单位', '简介'],
      ['京剧', '传统戏剧', '国家级', '北京市', '中国京剧院', '中国传统戏曲的主要剧种之一...'],
      ['昆曲', '传统戏剧', '国家级', '江苏省苏州市', '江苏省苏州昆剧院', '中国最古老的剧种之一...'],
      ['说明', '必填', '可选值:国家级/省级/市级/县级', '必填,系统将自动识别省份', '可选', '必填']
    ]
    const ws = XLSX.utils.aoa_to_sheet(templateData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '非遗数据模板')
    XLSX.writeFile(wb, '非物质文化遗产数据导入模板.xlsx')
  } else {
    templateData = [
      ['姓名', '性别', '民族', '类别', '项目编号', '项目名称', '公布时间', '申报地区', '申报单位', '简介'],
      ['梅兰芳', '男', '汉族', '传统戏剧', 'Ⅰ-1', '京剧', '2006年', '北京市', '中国京剧院', '京剧艺术大师，开创了梅派艺术'],
      ['李金顺', '女', '汉族', '曲艺', 'Ⅴ-1', '京韵大鼓', '2006年', '天津市', '天津曲艺团', '京韵大鼓代表性传承人'],
      ['说明', '必填', '可选', '必填', '必填', '必填', '必填', '必填', '必填,系统将自动识别省份', '必填']
    ]
    const ws = XLSX.utils.aoa_to_sheet(templateData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '传承人数据模板')
    XLSX.writeFile(wb, '传承人数据导入模板.xlsx')
  }
}

// 重置导入
const resetImport = () => {
  previewData.value = []
  importResult.value = null
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

// 确认导入
const confirmImport = async () => {
  if (previewData.value.length === 0) {
    alert('没有可导入的数据')
    return
  }
  
  isImporting.value = true
  
  try {
    if (currentTab.value === 'heritage') {
      // 非遗项目导入
      const heritageData = previewData.value.map(item => {
        // 根据申报地区提取省份名称
        const declarationArea = item.申报地区 || ''
        let provinceName = '北京市' // 默认值
        
        // 从申报地区中提取省份
        if (declarationArea.includes('北京')) {
          provinceName = '北京市'
        } else if (declarationArea.includes('上海')) {
          provinceName = '上海市'
        } else if (declarationArea.includes('天津')) {
          provinceName = '天津市'
        } else if (declarationArea.includes('重庆')) {
          provinceName = '重庆市'
        } else if (declarationArea.includes('河北')) {
          provinceName = '河北省'
        } else if (declarationArea.includes('山西')) {
          provinceName = '山西省'
        } else if (declarationArea.includes('辽宁')) {
          provinceName = '辽宁省'
        } else if (declarationArea.includes('吉林')) {
          provinceName = '吉林省'
        } else if (declarationArea.includes('黑龙江')) {
          provinceName = '黑龙江省'
        } else if (declarationArea.includes('江苏')) {
          provinceName = '江苏省'
        } else if (declarationArea.includes('浙江')) {
          provinceName = '浙江省'
        } else if (declarationArea.includes('安徽')) {
          provinceName = '安徽省'
        } else if (declarationArea.includes('福建')) {
          provinceName = '福建省'
        } else if (declarationArea.includes('江西')) {
          provinceName = '江西省'
        } else if (declarationArea.includes('山东')) {
          provinceName = '山东省'
        } else if (declarationArea.includes('河南')) {
          provinceName = '河南省'
        } else if (declarationArea.includes('湖北')) {
          provinceName = '湖北省'
        } else if (declarationArea.includes('湖南')) {
          provinceName = '湖南省'
        } else if (declarationArea.includes('广东')) {
          provinceName = '广东省'
        } else if (declarationArea.includes('海南')) {
          provinceName = '海南省'
        } else if (declarationArea.includes('四川')) {
          provinceName = '四川省'
        } else if (declarationArea.includes('贵州')) {
          provinceName = '贵州省'
        } else if (declarationArea.includes('云南')) {
          provinceName = '云南省'
        } else if (declarationArea.includes('陕西')) {
          provinceName = '陕西省'
        } else if (declarationArea.includes('甘肃')) {
          provinceName = '甘肃省'
        } else if (declarationArea.includes('青海')) {
          provinceName = '青海省'
        } else if (declarationArea.includes('台湾')) {
          provinceName = '台湾省'
        } else if (declarationArea.includes('内蒙古')) {
          provinceName = '内蒙古自治区'
        } else if (declarationArea.includes('广西')) {
          provinceName = '广西壮族自治区'
        } else if (declarationArea.includes('西藏')) {
          provinceName = '西藏自治区'
        } else if (declarationArea.includes('宁夏')) {
          provinceName = '宁夏回族自治区'
        } else if (declarationArea.includes('新疆')) {
          provinceName = '新疆维吾尔自治区'
        } else if (declarationArea.includes('香港')) {
          provinceName = '香港特别行政区'
        } else if (declarationArea.includes('澳门')) {
          provinceName = '澳门特别行政区'
        }
        
        return {
          provinceName: provinceName,
          name: item.名称,
          category: item.类别,
          level: item.类型,
          declarationArea: declarationArea,
          protectionUnit: item.保护单位,
          description: item.简介,
          coverImage: ''
        }
      })
      
      const res = await heritageApi.batchImport(heritageData)
      
      if (res.code === 200) {
        importResult.value = {
          success: true,
          message: res.data || '导入成功'
        }
        setTimeout(() => {
          resetImport()
        }, 2000)
      } else {
        importResult.value = {
          success: false,
          message: res.message || '导入失败,请重试'
        }
      }
    } else {
      // 传承人导入
      const inheritorData = previewData.value.map(item => {
        // 根据申报地区提取省份名称
        const declarationArea = item.申报地区 || ''
        let provinceName = '北京市' // 默认值
        
        // 从申报地区中提取省份（同上逻辑）
        if (declarationArea.includes('北京')) {
          provinceName = '北京市'
        } else if (declarationArea.includes('上海')) {
          provinceName = '上海市'
        } else if (declarationArea.includes('天津')) {
          provinceName = '天津市'
        } else if (declarationArea.includes('重庆')) {
          provinceName = '重庆市'
        } else if (declarationArea.includes('河北')) {
          provinceName = '河北省'
        } else if (declarationArea.includes('山西')) {
          provinceName = '山西省'
        } else if (declarationArea.includes('辽宁')) {
          provinceName = '辽宁省'
        } else if (declarationArea.includes('吉林')) {
          provinceName = '吉林省'
        } else if (declarationArea.includes('黑龙江')) {
          provinceName = '黑龙江省'
        } else if (declarationArea.includes('江苏')) {
          provinceName = '江苏省'
        } else if (declarationArea.includes('浙江')) {
          provinceName = '浙江省'
        } else if (declarationArea.includes('安徽')) {
          provinceName = '安徽省'
        } else if (declarationArea.includes('福建')) {
          provinceName = '福建省'
        } else if (declarationArea.includes('江西')) {
          provinceName = '江西省'
        } else if (declarationArea.includes('山东')) {
          provinceName = '山东省'
        } else if (declarationArea.includes('河南')) {
          provinceName = '河南省'
        } else if (declarationArea.includes('湖北')) {
          provinceName = '湖北省'
        } else if (declarationArea.includes('湖南')) {
          provinceName = '湖南省'
        } else if (declarationArea.includes('广东')) {
          provinceName = '广东省'
        } else if (declarationArea.includes('海南')) {
          provinceName = '海南省'
        } else if (declarationArea.includes('四川')) {
          provinceName = '四川省'
        } else if (declarationArea.includes('贵州')) {
          provinceName = '贵州省'
        } else if (declarationArea.includes('云南')) {
          provinceName = '云南省'
        } else if (declarationArea.includes('陕西')) {
          provinceName = '陕西省'
        } else if (declarationArea.includes('甘肃')) {
          provinceName = '甘肃省'
        } else if (declarationArea.includes('青海')) {
          provinceName = '青海省'
        } else if (declarationArea.includes('台湾')) {
          provinceName = '台湾省'
        } else if (declarationArea.includes('内蒙古')) {
          provinceName = '内蒙古自治区'
        } else if (declarationArea.includes('广西')) {
          provinceName = '广西壮族自治区'
        } else if (declarationArea.includes('西藏')) {
          provinceName = '西藏自治区'
        } else if (declarationArea.includes('宁夏')) {
          provinceName = '宁夏回族自治区'
        } else if (declarationArea.includes('新疆')) {
          provinceName = '新疆维吾尔自治区'
        } else if (declarationArea.includes('香港')) {
          provinceName = '香港特别行政区'
        } else if (declarationArea.includes('澳门')) {
          provinceName = '澳门特别行政区'
        }
        
        return {
          provinceName: provinceName,
          name: item.姓名,
          gender: item.性别,
          nation: item.民族,
          category: item.类别,
          projectCode: item.项目编号,
          projectName: item.项目名称,
          publishTime: item.公布时间,
          declarationArea: declarationArea,
          declarationUnit: item.申报单位,
          description: item.简介
        }
      })
      
      const res = await heritageApi.batchImportInheritors(inheritorData)
      
      if (res.code === 200) {
        importResult.value = {
          success: true,
          message: res.data || '导入成功'
        }
        setTimeout(() => {
          resetImport()
        }, 2000)
      } else {
        importResult.value = {
          success: false,
          message: res.message || '导入失败,请重试'
        }
      }
    }
  } catch (error) {
    console.error('导入失败:', error)
    importResult.value = {
      success: false,
      message: '导入失败,请检查网络连接或数据格式。错误信息: ' + (error.response?.data?.message || error.message)
    }
  } finally {
    isImporting.value = false
  }
}
</script>

<style scoped>
.data-import-page {
  min-height: 100vh;
  background: #f5f5f5;
  color: #333333;
  padding-top: 64px;
  overflow-y: auto;
}

.import-header {
  position: relative;
  padding: 40px 10%;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
}

.back-btn {
  position: absolute;
  top: 30px;
  left: 40px;
  padding: 10px 20px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  color: #333333;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.back-btn:hover {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}

.header-content {
  text-align: center;
}

.header-content h1 {
  font-size: 42px;
  margin: 0 0 16px 0;
  color: #dc2626;
  font-weight: 700;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.subtitle {
  font-size: 18px;
  color: #666666;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.import-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 标签页 */
.tab-container {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  background: #ffffff;
  padding: 8px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.tab-btn {
  flex: 1;
  padding: 16px 32px;
  background: transparent;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #666666;
  cursor: pointer;
  transition: all 0.3s;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.tab-btn:hover {
  background: #f5f5f5;
  color: #dc2626;
}

.tab-btn.active {
  background: #dc2626;
  color: #ffffff;
}

/* 上传区域 */
.upload-section {
  background: #ffffff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 32px;
}

.upload-area {
  border: 2px dashed #e5e7eb;
  border-radius: 12px;
  padding: 60px 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #f9fafb;
}

.upload-area:hover,
.upload-area.drag-over {
  border-color: #dc2626;
  background: #fef2f2;
}

.upload-icon {
  color: #dc2626;
  margin-bottom: 20px;
}

.upload-area h3 {
  font-size: 20px;
  color: #333333;
  margin: 0 0 12px 0;
  font-weight: 600;
}

.upload-area p {
  color: #666666;
  font-size: 14px;
  margin: 0;
}

/* 模板下载 */
.template-section {
  margin-top: 32px;
  padding-top: 32px;
  border-top: 1px solid #e5e7eb;
}

.template-section h4 {
  font-size: 16px;
  color: #333333;
  margin: 0 0 16px 0;
  font-weight: 600;
}

.download-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.download-btn:hover {
  background: #b91c1c;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.template-tip {
  margin-top: 12px;
  color: #666666;
  font-size: 13px;
}

/* 预览区域 */
.preview-section {
  background: #ffffff;
  border-radius: 12px;
  padding: 32px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.preview-header h3 {
  font-size: 20px;
  color: #333333;
  margin: 0;
  font-weight: 600;
}

.preview-count {
  color: #666666;
  font-size: 14px;
}

.preview-table-wrapper {
  overflow-x: auto;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  max-height: 400px;
  overflow-y: auto;
}

.preview-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.preview-table thead {
  position: sticky;
  top: 0;
  background: #f9fafb;
  z-index: 10;
}

.preview-table th,
.preview-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 1px solid #e5e7eb;
  white-space: nowrap;
}

.preview-table th {
  font-weight: 600;
  color: #333333;
  background: #f9fafb;
}

.preview-table td {
  color: #666666;
}

.description-cell {
  max-width: 300px;
  overflow: hidden;
  text-overflow: ellipsis;
}

.preview-table tbody tr:hover {
  background: #fef2f2;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e5e7eb;
}

.cancel-btn,
.import-btn {
  padding: 12px 32px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn {
  background: #ffffff;
  color: #666666;
  border: 1px solid #e5e7eb;
}

.cancel-btn:hover {
  background: #f5f5f5;
  border-color: #999999;
}

.import-btn {
  background: #dc2626;
  color: #ffffff;
}

.import-btn:hover:not(:disabled) {
  background: #b91c1c;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.import-btn:disabled {
  background: #999999;
  cursor: not-allowed;
}

/* 结果区域 */
.result-section {
  margin-top: 32px;
}

.result-message {
  padding: 32px;
  border-radius: 12px;
  text-align: center;
  animation: fadeInUp 0.5s ease-out;
}

.result-message.success {
  background: #ecfdf5;
  border: 1px solid #10b981;
}

.result-message.error {
  background: #fef2f2;
  border: 1px solid #dc2626;
}

.result-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: bold;
}

.result-message.success .result-icon {
  background: #10b981;
  color: #ffffff;
}

.result-message.error .result-icon {
  background: #dc2626;
  color: #ffffff;
}

.result-message h4 {
  font-size: 20px;
  margin: 0 0 8px 0;
  font-weight: 600;
}

.result-message.success h4 {
  color: #10b981;
}

.result-message.error h4 {
  color: #dc2626;
}

.result-message p {
  margin: 0;
  color: #666666;
  font-size: 14px;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式布局 */
@media (max-width: 768px) {
  .import-header {
    padding: 30px 20px;
  }

  .back-btn {
    left: 16px;
    top: 16px;
    padding: 8px 16px;
    font-size: 13px;
  }

  .header-content h1 {
    font-size: 28px;
  }

  .subtitle {
    font-size: 14px;
  }

  .upload-section {
    padding: 24px;
  }

  .upload-area {
    padding: 40px 20px;
  }

  .upload-area h3 {
    font-size: 16px;
  }

  .preview-section {
    padding: 20px;
  }

  .preview-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .preview-table {
    font-size: 12px;
  }

  .preview-table th,
  .preview-table td {
    padding: 8px 12px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .cancel-btn,
  .import-btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .import-header {
    padding: 24px 16px;
  }

  .back-btn {
    left: 12px;
    top: 12px;
    padding: 6px 12px;
    font-size: 12px;
  }

  .header-content h1 {
    font-size: 24px;
  }

  .subtitle {
    font-size: 13px;
  }

  .upload-section {
    padding: 16px;
  }

  .upload-area {
    padding: 30px 16px;
  }

  .upload-icon {
    width: 48px;
    height: 48px;
  }

  .preview-section {
    padding: 16px;
  }

  .result-icon {
    width: 48px;
    height: 48px;
    font-size: 24px;
  }

  .result-message h4 {
    font-size: 16px;
  }

  .result-message p {
    font-size: 13px;
  }
}
</style>
