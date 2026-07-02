<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import PageHeader from '@/components/PageHeader.vue'
import { listLeads, createLead } from '@/api/crm'
import type { LeadVO } from '@/types'

const loading = ref(false)
const tableData = ref<LeadVO[]>([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 20, keyword: '', status: '', poolType: '' })
const dialogVisible = ref(false)
const form = reactive({ name: '', mobile: '', utmSource: '' })

async function loadData() {
  loading.value = true
  try {
    const res = await listLeads(query)
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

async function handleCreate() {
  await createLead(form)
  ElMessage.success('线索创建成功')
  dialogVisible.value = false
  form.name = ''
  form.mobile = ''
  form.utmSource = ''
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div>
    <PageHeader title="线索管理">
      <template #actions>
        <el-button type="primary" @click="dialogVisible = true">新建线索</el-button>
      </template>
    </PageHeader>

    <el-card shadow="never">
      <el-form :inline="true" :model="query" class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="query.keyword" placeholder="姓名/手机号" clearable @keyup.enter="loadData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 120px">
            <el-option label="新建" value="NEW" />
            <el-option label="跟进中" value="FOLLOWING" />
            <el-option label="已转化" value="CONVERTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="池类型">
          <el-select v-model="query.poolType" clearable placeholder="全部" style="width: 120px">
            <el-option label="私海" value="PRIVATE" />
            <el-option label="公海" value="PUBLIC" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table v-loading="loading" :data="tableData" stripe>
        <el-table-column prop="leadNo" label="线索编号" width="140" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="mobile" label="手机号" width="130" />
        <el-table-column prop="channelName" label="渠道" width="120" />
        <el-table-column prop="poolType" label="池类型" width="90" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="lastFollowAt" label="最近跟进" min-width="160" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
      </el-table>

      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pagination"
        @current-change="loadData"
        @size-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="新建线索" width="420px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="form.mobile" />
        </el-form-item>
        <el-form-item label="来源">
          <el-input v-model="form.utmSource" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.filter-form {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
