<template>
  <div class="user-attendance-container">
    <div class="today-section">
      <el-card shadow="never" class="today-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">今日签到</span>
            <span class="today-date">{{ currentDate }}</span>
          </div>
        </template>

        <div class="today-content" v-loading="loading">
          <div class="clock-section">
            <div class="clock-display">
              <div class="clock-time">{{ currentTime }}</div>
              <div class="clock-status">
                <el-tag :type="getStatusTagType(overallStatus)" effect="dark" size="large">
                  {{ getOverallStatusText() }}
                </el-tag>
              </div>
            </div>
          </div>

          <div class="checkin-info-section">
            <div class="checkin-item">
              <div class="checkin-label">
                <el-icon :size="18" color="#67c23a"><Sunny /></el-icon>
                <span>上班签到</span>
              </div>
              <div class="checkin-value" :class="{ 'has-value': checkedIn }">
                <template v-if="checkedIn">
                  <span class="time">{{ formatTime(todayAttendance?.checkInTime) }}</span>
                  <el-tag :type="getStatusTagType(todayAttendance?.status)" effect="light" size="small">
                    {{ getStatusText(todayAttendance?.status) }}
                  </el-tag>
                </template>
                <template v-else>
                  <span class="no-time">--:--</span>
                </template>
              </div>
            </div>

            <div class="checkin-divider"></div>

            <div class="checkin-item">
              <div class="checkin-label">
                <el-icon :size="18" color="#409eff"><Moon /></el-icon>
                <span>下班签退</span>
              </div>
              <div class="checkin-value" :class="{ 'has-value': checkedOut }">
                <template v-if="checkedOut">
                  <span class="time">{{ formatTime(todayAttendance?.checkOutTime) }}</span>
                  <el-tag v-if="todayAttendance?.status === 3" type="warning" effect="light" size="small">
                    早退
                  </el-tag>
                </template>
                <template v-else>
                  <span class="no-time">--:--</span>
                </template>
              </div>
            </div>
          </div>

          <div class="checkin-actions">
            <el-button
              :type="checkedIn ? 'default' : 'primary'"
              :disabled="checkedIn"
              :loading="checkInLoading"
              size="large"
              class="checkin-btn"
              @click="handleCheckIn"
            >
              <el-icon><CircleCheck /></el-icon>
              {{ checkedIn ? '已签到' : '签到' }}
            </el-button>
            <el-button
              :type="checkedOut ? 'default' : 'warning'"
              :disabled="!checkedIn || checkedOut"
              :loading="checkOutLoading"
              size="large"
              class="checkin-btn"
              @click="handleCheckOut"
            >
              <el-icon><CircleClose /></el-icon>
              {{ checkedOut ? '已签退' : '签退' }}
            </el-button>
          </div>

          <div v-if="todayAttendance?.adminComment" class="admin-comment-section">
            <div class="comment-header">
              <el-icon :size="16" color="#e6a23c"><ChatDotRound /></el-icon>
              <span class="comment-title">管理员批注</span>
              <span v-if="todayAttendance?.commentTime" class="comment-time">
                {{ formatDateTime(todayAttendance.commentTime) }}
              </span>
            </div>
            <div class="comment-content">
              {{ todayAttendance.adminComment }}
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="stats-section">
      <el-row :gutter="24">
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card normal">
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics?.normalDays || 0 }}</span>
              <span class="stat-label">正常</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card late">
            <div class="stat-icon">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics?.lateDays || 0 }}</span>
              <span class="stat-label">迟到</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card early">
            <div class="stat-icon">
              <el-icon :size="28"><Timer /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics?.earlyLeaveDays || 0 }}</span>
              <span class="stat-label">早退</span>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="12" :md="6" :lg="6">
          <div class="stat-card rate">
            <div class="stat-icon">
              <el-icon :size="28"><DataLine /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ statistics?.attendanceRate?.toFixed(1) || 0 }}%</span>
              <span class="stat-label">出勤率</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="record-section">
      <el-card shadow="hover" class="record-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">本月考勤记录</span>
            <div class="month-selector">
              <el-date-picker
                v-model="selectedMonth"
                type="month"
                placeholder="选择月份"
                format="YYYY年MM月"
                value-format="YYYY-MM"
                :clearable="false"
                @change="handleMonthChange"
              />
            </div>
          </div>
        </template>

        <div class="record-table" v-loading="recordLoading">
          <el-table
            :data="monthAttendance"
            :empty-text="暂无考勤记录"
            style="width: 100%"
          >
            <el-table-column prop="date" label="日期" width="140">
              <template #default="scope">
                {{ formatDate(scope.row.date) }}
              </template>
            </el-table-column>
            <el-table-column prop="checkInTime" label="上班时间" width="140">
              <template #default="scope">
                <span :class="{ 'text-muted': !scope.row.checkInTime }">
                  {{ scope.row.checkInTime ? formatTime(scope.row.checkInTime) : '--:--' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="checkOutTime" label="下班时间" width="140">
              <template #default="scope">
                <span :class="{ 'text-muted': !scope.row.checkOutTime }">
                  {{ scope.row.checkOutTime ? formatTime(scope.row.checkOutTime) : '--:--' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusTagType(scope.row.status)" effect="light" size="small">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="location" label="位置" width="180">
              <template #default="scope">
                <span v-if="scope.row.location">{{ scope.row.location }}</span>
                <span v-else class="text-muted">--</span>
              </template>
            </el-table-column>
            <el-table-column prop="adminComment" label="管理员批注" min-width="180">
              <template #default="scope">
                <div v-if="scope.row.adminComment" class="table-comment-cell">
                  <el-tooltip :content="scope.row.adminComment" placement="top" effect="dark">
                    <span class="comment-preview">{{ truncateText(scope.row.adminComment, 15) }}</span>
                  </el-tooltip>
                  <el-tag v-if="scope.row.commentTime" type="warning" size="small" effect="light">
                    已批注
                  </el-tag>
                </div>
                <span v-else class="text-muted">--</span>
              </template>
            </el-table-column>
          </el-table>

          <div v-if="monthAttendance.length === 0" class="empty-record">
            <el-empty description="本月暂无考勤记录" :image-size="80" />
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Sunny,
  Moon,
  CircleCheck,
  CircleClose,
  Warning,
  Timer,
  DataLine,
  Location,
  ArrowRight,
  ChatDotRound
} from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import {
  checkIn,
  checkOut,
  getTodayAttendance,
  getMonthAttendance,
  getAttendanceStatistics
} from '@/api/attendance'

const loading = ref(false)
const checkInLoading = ref(false)
const checkOutLoading = ref(false)
const recordLoading = ref(false)

const currentTime = ref(dayjs().format('HH:mm:ss'))
const currentDate = computed(() => dayjs().format('YYYY年MM月DD日 dddd'))

const todayAttendance = ref(null)
const checkedIn = ref(false)
const checkedOut = ref(false)
const overallStatus = ref(0)

const monthAttendance = ref([])
const statistics = ref({})
const selectedMonth = ref(dayjs().format('YYYY-MM'))

let timeTimer = null

const startTimer = () => {
  timeTimer = setInterval(() => {
    currentTime.value = dayjs().format('HH:mm:ss')
  }, 1000)
}

const stopTimer = () => {
  if (timeTimer) {
    clearInterval(timeTimer)
    timeTimer = null
  }
}

const getStatusText = (status) => {
  const statusMap = {
    0: '未签到',
    1: '正常',
    2: '迟到',
    3: '早退',
    4: '缺勤'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'danger',
    4: 'info'
  }
  return typeMap[status] || 'info'
}

const getOverallStatusText = () => {
  if (checkedIn.value && checkedOut.value) {
    return todayAttendance.value?.status === 1 ? '今日已完成' : '今日已完成'
  }
  if (checkedIn.value) {
    return '工作中'
  }
  return '待签到'
}

const formatTime = (time) => {
  if (!time) return '--:--'
  return dayjs(time, 'HH:mm:ss').format('HH:mm')
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return dayjs(dateTime).format('YYYY-MM-DD HH:mm')
}

const truncateText = (text, maxLength) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

const fetchTodayAttendance = async () => {
  loading.value = true
  try {
    const res = await getTodayAttendance()
    if (res.code === 200) {
      todayAttendance.value = res.data.attendance
      checkedIn.value = res.data.checkedIn
      checkedOut.value = res.data.checkedOut
      
      if (todayAttendance.value) {
        overallStatus.value = todayAttendance.value.status || 0
      }
    }
  } catch (error) {
    console.error('获取今日考勤状态失败', error)
  } finally {
    loading.value = false
  }
}

const fetchMonthAttendance = async () => {
  recordLoading.value = true
  try {
    const monthDate = selectedMonth.value + '-01'
    const res = await getMonthAttendance(monthDate)
    if (res.code === 200) {
      monthAttendance.value = res.data || []
    }
  } catch (error) {
    console.error('获取月度考勤记录失败', error)
  } finally {
    recordLoading.value = false
  }
}

const fetchStatistics = async () => {
  try {
    const monthDate = selectedMonth.value + '-01'
    const res = await getAttendanceStatistics(monthDate)
    if (res.code === 200) {
      statistics.value = res.data || {}
    }
  } catch (error) {
    console.error('获取考勤统计失败', error)
  }
}

const handleCheckIn = async () => {
  try {
    await ElMessageBox.confirm('确定要进行上班签到吗？', '签到确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
    return
  }

  checkInLoading.value = true
  try {
    const res = await checkIn()
    if (res.code === 200) {
      ElMessage.success('签到成功！')
      await fetchTodayAttendance()
      await fetchMonthAttendance()
      await fetchStatistics()
    }
  } catch (error) {
    console.error('签到失败', error)
  } finally {
    checkInLoading.value = false
  }
}

const handleCheckOut = async () => {
  try {
    await ElMessageBox.confirm('确定要进行下班签退吗？', '签退确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
    return
  }

  checkOutLoading.value = true
  try {
    const res = await checkOut()
    if (res.code === 200) {
      ElMessage.success('签退成功！')
      await fetchTodayAttendance()
      await fetchMonthAttendance()
      await fetchStatistics()
    }
  } catch (error) {
    console.error('签退失败', error)
  } finally {
    checkOutLoading.value = false
  }
}

const handleMonthChange = () => {
  fetchMonthAttendance()
  fetchStatistics()
}

onMounted(() => {
  startTimer()
  fetchTodayAttendance()
  fetchMonthAttendance()
  fetchStatistics()
})

onUnmounted(() => {
  stopTimer()
})
</script>

<style lang="scss" scoped>
.user-attendance-container {
  .today-section {
    margin-bottom: 24px;

    .today-card {
      border-radius: 16px;
      border: none;

      :deep(.el-card__header) {
        padding: 20px 32px;
        border-bottom: 1px solid #f0f2f5;
      }

      :deep(.el-card__body) {
        padding: 32px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .card-title {
          font-size: 18px;
          font-weight: 600;
          color: #333;
        }

        .today-date {
          font-size: 14px;
          color: #909399;
        }
      }

      .today-content {
        .clock-section {
          text-align: center;
          margin-bottom: 32px;

          .clock-display {
            .clock-time {
              font-size: 48px;
              font-weight: 700;
              color: #333;
              font-family: 'Courier New', monospace;
              margin-bottom: 16px;
            }
          }
        }

        .checkin-info-section {
          display: flex;
          justify-content: center;
          align-items: center;
          gap: 48px;
          margin-bottom: 32px;

          .checkin-divider {
            width: 1px;
            height: 60px;
            background-color: #e4e7ed;
          }

          .checkin-item {
            display: flex;
            flex-direction: column;
            align-items: center;
            gap: 12px;

            .checkin-label {
              display: flex;
              align-items: center;
              gap: 8px;
              font-size: 15px;
              color: #606266;
              font-weight: 500;
            }

            .checkin-value {
              display: flex;
              align-items: center;
              gap: 8px;

              &.has-value {
                .time {
                  font-size: 24px;
                  font-weight: 600;
                  color: #333;
                }
              }

              .no-time {
                font-size: 24px;
                font-weight: 500;
                color: #c0c4cc;
              }
            }
          }
        }

        .checkin-actions {
          display: flex;
          justify-content: center;
          gap: 24px;

          .checkin-btn {
            min-width: 140px;
            height: 48px;
            font-size: 16px;
            border-radius: 24px;
          }
        }
      }
    }
  }

  .stats-section {
    margin-bottom: 24px;

    .stat-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      display: flex;
      align-items: center;
      gap: 16px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
      transition: all 0.3s;
      cursor: pointer;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
      }

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      .stat-info {
        display: flex;
        flex-direction: column;

        .stat-value {
          font-size: 28px;
          font-weight: 700;
          color: #333;
          line-height: 1.2;
        }

        .stat-label {
          font-size: 13px;
          color: #909399;
          margin-top: 4px;
        }
      }

      &.normal {
        .stat-icon {
          background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
          color: #fff;
        }
      }

      &.late {
        .stat-icon {
          background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
          color: #fff;
        }
      }

      &.early {
        .stat-icon {
          background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
          color: #fff;
        }
      }

      &.rate {
        .stat-icon {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: #fff;
        }
      }
    }
  }

  .record-section {
    .record-card {
      border-radius: 12px;
      border: none;

      :deep(.el-card__header) {
        padding: 16px 20px;
        border-bottom: 1px solid #f0f2f5;
      }

      :deep(.el-card__body) {
        padding: 20px;
      }

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #333;
        }
      }

      .record-table {
          :deep(.el-table) {
            border-radius: 8px;
            overflow: hidden;

            th {
              background-color: #f5f7fa !important;
              font-weight: 600;
            }

            td, th {
              padding: 14px 16px;
            }
          }

          .text-muted {
            color: #c0c4cc;
          }

          .empty-record {
            padding: 20px 0;
          }

          .table-comment-cell {
            display: flex;
            align-items: center;
            gap: 8px;

            .comment-preview {
              color: #606266;
              cursor: help;
            }
          }
        }
      }
    }

    .today-section {
      .today-card {
        .today-content {
          .admin-comment-section {
            margin-top: 24px;
            padding: 16px 20px;
            background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
            border-radius: 12px;
            border: 1px solid #fcd34d;

            .comment-header {
              display: flex;
              align-items: center;
              gap: 8px;
              margin-bottom: 12px;

              .comment-title {
                font-size: 14px;
                font-weight: 600;
                color: #92400e;
              }

              .comment-time {
                margin-left: auto;
                font-size: 12px;
                color: #b45309;
              }
            }

            .comment-content {
              font-size: 14px;
              color: #78350f;
              line-height: 1.6;
              white-space: pre-wrap;
            }
          }
        }
      }
    }
  }

@media (max-width: 768px) {
  .user-attendance-container {
    .today-section {
      .today-card {
        :deep(.el-card__header) {
          padding: 16px 20px;
        }

        :deep(.el-card__body) {
          padding: 20px;
        }

        .today-content {
          .clock-section {
            .clock-display {
              .clock-time {
                font-size: 36px;
              }
            }
          }

          .checkin-info-section {
            gap: 24px;

            .checkin-item {
              .checkin-value {
                .time, .no-time {
                  font-size: 20px;
                }
              }
            }
          }

          .checkin-actions {
            flex-direction: column;
            gap: 12px;

            .checkin-btn {
              width: 100%;
            }
          }
        }
      }
    }

    .stats-section {
      .stat-card {
        margin-bottom: 16px;
      }
    }
  }
}
</style>
