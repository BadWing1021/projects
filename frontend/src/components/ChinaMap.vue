<!-- src/components/ChinaMap.vue -->
<template>
  <div class="map-container" ref="mapRef">
    <div ref="chartRef" class="chart"></div>


    <ProvinceTooltip
        v-if="tooltipVisible"
        :province="currentProvince"
        :position="tooltipPosition"
        @close="tooltipVisible = false"
        @view-detail="goToDetail"
        @view-all="goToProvinceAll"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { heritageApi } from '../api/heritage'
import ProvinceTooltip from './ProvinceTooltip.vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const mapRef = ref(null)
const chartRef = ref(null)
const chart = ref(null)
const tooltipVisible = ref(false)
const currentProvince = ref(null)
const tooltipPosition = ref({ x: 0, y: 0 })
const provinceDataMap = new Map()

let resizeObserver = null

onMounted(async () => {
  await initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chart.value?.dispose()
  resizeObserver?.disconnect()
})

const handleResize = () => {
  chart.value?.resize()
}

const initChart = async () => {

  const res = await heritageApi.getMapData()
  if (res.code !== 200) return

  const provinces = res.data
  provinces.forEach(p => {
    provinceDataMap.set(p.provinceName, p)
  })


  const response = await fetch('/china.json')
  const chinaJson = await response.json()
  echarts.registerMap('china', chinaJson)


  chart.value = echarts.init(chartRef.value)

  const option = {
    backgroundColor: '#ffffff',
    tooltip: { show: false }, // 禁用默认tooltip，使用自定义
    geo: {
      map: 'china',
      roam: true,
      zoom: 1.2,
      center: [105, 36],
      label: {
        show: true,
        color: '#333333',
        fontSize: 11,
        fontFamily: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif'
      },
      itemStyle: {
        areaColor: '#f8f9fa',
        borderColor: '#d1d5db',
        borderWidth: 1
      },
      emphasis: {
        itemStyle: {
          areaColor: '#fee2e2',
          shadowBlur: 10,
          shadowColor: 'rgba(220, 38, 38, 0.2)'
        },
        label: {
          color: '#dc2626',
          fontSize: 13,
          fontWeight: 'bold'
        }
      }
    },
    series: [
      {
        type: 'map',
        geoIndex: 0,
        data: provinces.map(p => ({
          name: p.provinceName,
          value: p.heritageCount || 0,
          code: p.provinceCode,
          itemStyle: {
            areaColor: getColorByCount(p.heritageCount)
          }
        }))
      },
      {
        type: 'effectScatter',
        coordinateSystem: 'geo',
        data: provinces
            .filter(p => p.latitude && p.longitude)
            .map(p => ({
              name: p.provinceName,
              value: [p.longitude, p.latitude, p.heritageCount],
              code: p.provinceCode
            })),
        symbolSize: val => Math.sqrt(val[2]) * 3 || 8,
        showEffectOn: 'render',
        rippleEffect: {
          brushType: 'stroke',
          scale: 3
        },
        itemStyle: {
          color: '#dc2626',
          shadowBlur: 8,
          shadowColor: '#dc2626'
        },
        label: {
          show: false
        }
      }
    ]
  }

  chart.value.setOption(option)


  chart.value.on('mouseover', async (params) => {
    if (params.componentType === 'geo' || params.componentType === 'series') {
      const provinceName = params.name
      const basicInfo = provinceDataMap.get(provinceName)

      if (!basicInfo) return

    
      const detailRes = await heritageApi.getProvinceDetail(basicInfo.provinceCode)
      if (detailRes.code === 200) {
        currentProvince.value = detailRes.data
        tooltipPosition.value = {
          x: params.event.event.clientX,
          y: params.event.event.clientY
        }
        tooltipVisible.value = true
      }
    }
  })


  chart.value.getZr().on('click', (params) => {
    if (!params.target) {
      tooltipVisible.value = false
    }
  })
}

const getColorByCount = (count) => {
  if (!count) return '#f8f9fa'
  if (count > 20) return '#dc2626'
  if (count > 10) return '#ef4444'
  if (count > 5) return '#f97316'
  return '#fbbf24' // 金黄色
}

const goToDetail = (heritageId) => {
  tooltipVisible.value = false
  router.push(`/detail/${heritageId}`)
}
const goToProvinceAll = () => {
  tooltipVisible.value = false

  router.push(`/province/${currentProvince.value.provinceCode}`)
}

</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  position: relative;
  background: #ffffff;
  overflow: hidden;
  border-radius: 8px;
}

.chart {
  width: 100%;
  height: 100%;
}
</style>
