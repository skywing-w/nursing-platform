<template>
  <div class="app-container nursingPlan">
    <div class="searchBox">
      <el-form
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        v-show="showSearch"
        label-width="67px"
      >
        <el-form-item label="名称" prop="planName">
          <el-input
            v-model="queryParams.planName"
            placeholder="请输入"
            clearable
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select
            v-model="queryParams.status"
            placeholder="请选择"
            clearable
          >
            <el-option
              v-for="dict in nursing_plan_status"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
          <el-button type="primary" icon="Search" @click="handleQuery"
            >搜索</el-button
          >
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="10" class="newBtn mb8">
      <el-col :span="1.5">
        <el-button type="primary" icon="Plus" @click="handleAdd"
          >新增护理计划</el-button
        >
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="planList">
      <el-table-column label="序号" type="index" width="70" align="center" />
      <el-table-column label="名称" align="center" prop="planName" min-width="160" />
      <el-table-column
        label="创建时间"
        align="center"
        prop="createTime"
        width="200"
      >
        <template #default="scope">
          <span>{{
            parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}:{s}')
          }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="120">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column
        label="操作"
        align="center"
        fixed="right"
        width="300"
        class-name="small-padding fixed-width"
      >
        <template #default="scope">
          <el-button
            link
            type="primary"
            :disabled="isLinked(scope.row)"
            @click="handleUpdate(scope.row)"
          >
            <el-icon class="opIcon"><Edit /></el-icon>修改
          </el-button>
          <el-button
            link
            type="primary"
            class="btn-dl"
            :disabled="isLinked(scope.row)"
            @click="handleDelete(scope.row)"
          >
            <el-icon class="opIcon"><Delete /></el-icon>删除
          </el-button>
          <el-button link type="primary" @click="handleLook(scope.row)">
            <el-icon class="opIcon"><View /></el-icon>查看
          </el-button>
          <el-button
            link
            type="primary"
            :icon="scope.row.status == 0 ? 'Unlock' : 'Lock'"
            :disabled="isLinked(scope.row)"
            @click="handleEnable(scope.row)"
            >{{ scope.row.status == 1 ? '禁用' : '启用' }}</el-button
          >
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getNursingPalnList"
    />

    <!-- 新增 / 修改护理计划 -->
    <el-dialog
      :title="title"
      v-model="dialogVisible"
      width="900px"
      :close-on-click-modal="false"
      @close="handleDialogClose"
    >
      <el-form
        ref="planRef"
        :model="formData"
        :rules="rules"
        label-width="110px"
        label-position="right"
      >
        <el-form-item label="护理计划名称：" prop="planName">
          <el-input
            v-model="formData.planName"
            maxlength="10"
            show-word-limit
            type="text"
            clearable
            placeholder="请输入"
            class="planNameInput"
          />
        </el-form-item>

        <el-form-item label="状态：" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio
              v-for="dict in nursing_plan_status"
              :value="dict.value"
              :label="dict.value"
              :key="dict.value"
              >{{ dict.label }}</el-radio
            >
          </el-radio-group>
        </el-form-item>

        <el-form-item label="排序：" prop="sortNo">
          <div class="sortStepper">
            <el-button
              class="stepBtn"
              :disabled="Number(formData.sortNo) <= 1"
              @click="stepSort(-1)"
            >
              <el-icon><Minus /></el-icon>
            </el-button>
            <el-input-number
              v-model="formData.sortNo"
              :controls="false"
              :min="1"
              :max="maxSort"
              :precision="0"
              :step="1"
              @blur="textBlurNo"
              @change="textBlurNo"
            />
            <el-button
              class="stepBtn"
              :disabled="Number(formData.sortNo) >= maxSort"
              @click="stepSort(1)"
            >
              <el-icon><Plus /></el-icon>
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="护理项目：" class="projectItem">
          <div class="projectEditor">
            <div class="editorHead">
              <div class="col-name">护理项目名称</div>
              <div class="col-time">期望服务时间</div>
              <div class="col-cycle">执行周期</div>
              <div class="col-frequency">执行频次（次）</div>
              <div class="col-op">操作</div>
            </div>
            <div class="editorBody">
              <div v-if="nursingPalnList.length === 0" class="editorEmpty">
                暂无护理项目，请点击下方「添加护理项目」
              </div>
              <div
                class="editorRow"
                v-for="(item, index) in nursingPalnList"
                :key="index"
              >
                <div class="editorCell col-name">
                  <el-select
                    v-model="item.projectId"
                    placeholder="请选择"
                    clearable
                    filterable
                    :class="{ 'is-error': item.projectIdError }"
                    @change="() => clearError(index, 'projectIdError')"
                  >
                    <el-option
                      v-for="option in nursingProjectOptions"
                      :key="option.value"
                      :label="option.label"
                      :value="option.value"
                    />
                  </el-select>
                </div>
                <div class="editorCell col-time">
                  <el-time-picker
                    v-model="item.executeTime"
                    format="HH:mm"
                    value-format="HH:mm"
                    placeholder="请选择时间"
                    clearable
                    :class="{ 'is-error': item.executeTimeError }"
                    @change="() => clearError(index, 'executeTimeError')"
                  />
                </div>
                <div class="editorCell col-cycle">
                  <el-select
                    v-model="item.executeCycle"
                    placeholder="请选择"
                    :class="{ 'is-error': item.executeCycleError }"
                    @change="() => clearError(index, 'executeCycleError')"
                  >
                    <el-option
                      v-for="option in executeCycleOptions"
                      :key="option.value"
                      :label="option.label"
                      :value="option.value"
                    />
                  </el-select>
                </div>
                <div class="editorCell col-frequency">
                  <el-input-number
                    v-model="item.executeFrequency"
                    :controls="false"
                    :max="7"
                    :min="1"
                    :precision="0"
                    :step="1"
                    :class="{ 'is-error': item.executeFrequencyError }"
                    @change="() => clearError(index, 'executeFrequencyError')"
                  />
                </div>
                <div class="editorCell col-op">
                  <el-button
                    link
                    type="primary"
                    class="op-del"
                    @click="handleRowDel(index)"
                  >
                    <el-icon><Delete /></el-icon>删除
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          <div class="projectFooter">
            <span
              class="projectTip"
              :class="{ 'is-load-error': projectLoadError }"
              @click="projectLoadError && getAllProjectList()"
            >
              <template v-if="projectLoading">护理项目下拉数据：加载中…</template>
              <template v-else-if="projectLoadError"
                >护理项目下拉数据加载失败，点击重试</template
              >
              <template v-else
                >护理项目下拉数据：已加载
                {{ nursingProjectOptions.length }} 项（来源：/nursing/project/all）</template
              >
            </span>
            <el-button type="primary" plain icon="Plus" @click="handleRowAdd"
              >添加护理项目</el-button
            >
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogClose">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看 -->
    <DialogLook
      ref="lookRef"
      :visible="lookVisible"
      :base-data="formData"
      :palnData="nursingProjectOptions"
      @handle-close="handleLookClose"
    ></DialogLook>
  </div>
</template>

<script setup name="Plan">
import {
  addNursingPlan,
  delNursingPlan,
  getNursingPlan,
  listNursingPlan,
  planStatus,
  updateNursingPlan,
} from '@/api/nursing/nursingPlan';
import { getProjectAll } from '@/api/nursing/project';
import { nextTick, onMounted } from 'vue';
// 查看
import DialogLook from './look.vue'

const { proxy } = getCurrentInstance();
const { nursing_plan_status } = proxy.useDict('nursing_plan_status');

const queryRef = ref();
const planRef = ref();
const lookRef = ref();

const planList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const title = ref('');
const dialogVisible = ref(false);
const lookVisible = ref(false);

// 护理项目下拉数据（来源：/nursing/project/all）
const nursingProjectOptions = ref([]);
const projectLoading = ref(false);
const projectLoadError = ref(false);

const maxSort = ref(99999999);

const formData = ref({
  status: '1',
  sortNo: 1,
});

const queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  planName: null,
  status: null,
});

const rules = ref({
  planName: [
    {
      required: true,
      message: '护理计划名称为空，请输入护理计划名称',
      trigger: 'blur',
    },
  ],
  status: [
    {
      required: true,
      message: '状态为空，请选择状态',
      trigger: 'change',
    },
  ],
  sortNo: [
    {
      required: true,
      message: '排序为空，请选择排序',
      trigger: 'change',
    },
  ],
});

// 执行周期固定三项：每日 / 每周 / 每月，提交后端分别对应 0 / 1 / 2
const executeCycleOptions = [
  { label: '每日', value: 0 },
  { label: '每周', value: 1 },
  { label: '每月', value: 2 },
];

const getDefaultExecuteTime = () => '08:00';

// 初始化护理项目行
const initNursingPlanItem = () => ({
  projectId: '',
  projectIdError: false,
  executeTime: getDefaultExecuteTime(),
  executeTimeError: false,
  executeCycle: 0,
  executeCycleError: false,
  executeFrequency: 1,
  executeFrequencyError: false,
});

const nursingPalnList = ref([]);

// 护理项目是否已被其它行占用（提交前提示重复用）
const getDuplicateProjectIds = () => {
  const seen = new Set();
  const duplicates = new Set();
  nursingPalnList.value.forEach((item) => {
    if (!item.projectId) return;
    const id = String(item.projectId);
    if (seen.has(id)) duplicates.add(id);
    seen.add(id);
  });
  return duplicates;
};

const clearError = (index, key) => {
  if (nursingPalnList.value[index]) {
    nursingPalnList.value[index][key] = false;
  }
};

const handleRowAdd = () => {
  nursingPalnList.value.push(initNursingPlanItem());
};

const handleRowDel = (index) => {
  nursingPalnList.value.splice(index, 1);
};

// 查询所有护理项目
const getAllProjectList = () => {
  projectLoading.value = true;
  projectLoadError.value = false;
  getProjectAll()
    .then((res) => {
      nursingProjectOptions.value = (res.data || []).map((item) => ({
        label: item.label,
        value: String(item.value),
      }));
    })
    .catch(() => {
      nursingProjectOptions.value = [];
      projectLoadError.value = true;
    })
    .finally(() => {
      projectLoading.value = false;
    });
};

// 校验护理项目行
const validateNursingPlanList = () => {
  let isValid = true;
  nursingPalnList.value.forEach((item) => {
    item.projectIdError = !item.projectId;
    item.executeTimeError = !item.executeTime;
    item.executeCycleError = item.executeCycle === null || item.executeCycle === undefined || item.executeCycle === '';
    item.executeFrequencyError =
      item.executeFrequency === null ||
      item.executeFrequency === undefined ||
      item.executeFrequency === '';
    if (
      item.projectIdError ||
      item.executeTimeError ||
      item.executeCycleError ||
      item.executeFrequencyError
    ) {
      isValid = false;
    }
  });
  return isValid;
};

/** 查询护理计划列表 */
function getNursingPalnList() {
  loading.value = true;
  listNursingPlan(queryParams.value)
    .then((response) => {
      planList.value = response.rows;
      total.value = response.total;
    })
    .finally(() => {
      loading.value = false;
    });
}

// 该计划是否已被护理任务引用
const isLinked = (row) => row && row.linked > 0;

// 重置表单默认值
const resetFormData = () => {
  formData.value = {
    planName: null,
    status: '1',
    sortNo: 1,
  };
  nursingPalnList.value = [];
  nextTick(() => planRef.value && planRef.value.clearValidate());
};

// 弹窗关闭（确定 / 取消 / 右上角关闭）
function handleDialogClose() {
  dialogVisible.value = false;
  resetFormData();
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getNursingPalnList();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm('queryRef');
  handleQuery();
}

/** 新增按钮操作 */
function handleAdd() {
  resetFormData();
  nursingPalnList.value = [initNursingPlanItem()];
  title.value = '新增护理计划';
  dialogVisible.value = true;
  // 每次打开都重新拉取全部护理项目，保证下拉是最新数据
  getAllProjectList();
}

/** 修改按钮操作 */
function handleUpdate(row) {
  if (isLinked(row)) return;
  resetFormData();
  title.value = '修改护理计划';
  dialogVisible.value = true;
  getDetails(row.id);
  getAllProjectList();
}

// 获取详情
const getDetails = (id) => {
  getNursingPlan(id).then((response) => {
    const data = response.data || {};
    formData.value = {
      ...data,
      status: String(data.status),
    };
    // 统一数据类型：项目 ID 转字符串，执行周期转数字，保证下拉回显正确
    nursingPalnList.value = (data.projectPlans || []).map((item) => ({
      ...item,
      projectId: item.projectId === null || item.projectId === undefined ? '' : String(item.projectId),
      executeCycle: Number(item.executeCycle),
      executeFrequency: Number(item.executeFrequency),
      projectIdError: false,
      executeTimeError: false,
      executeCycleError: false,
      executeFrequencyError: false,
    }));
  });
};

/** 提交按钮 */
function submitForm() {
  planRef.value.validate((valid) => {
    if (!valid) return;
    if (nursingPalnList.value.length === 0) {
      proxy.$modal.msgError('请至少添加一条护理项目');
      return;
    }
    if (!validateNursingPlanList()) {
      proxy.$modal.msgError('护理项目信息不完整，请重新设置');
      return;
    }

    // 同一计划内护理项目不允许重复
    const duplicateIds = getDuplicateProjectIds();
    if (duplicateIds.size > 0) {
      nursingPalnList.value.forEach((item) => {
        item.projectIdError = duplicateIds.has(String(item.projectId));
      });
      proxy.$modal.msgError('请勿选择重复的护理项目');
      return;
    }

    // 保留行的 id 等后端字段，仅剔除前端校验标记并统一类型
    const projectPlans = nursingPalnList.value.map(
      ({
        projectIdError,
        executeTimeError,
        executeCycleError,
        executeFrequencyError,
        ...item
      }) => ({
        ...item,
        executeCycle: Number(item.executeCycle),
        executeFrequency: Number(item.executeFrequency),
      })
    );
    const payload = { ...formData.value, projectPlans };

    if (payload.id != null) {
      updateNursingPlan(payload).then(() => {
        proxy.$modal.msgSuccess('修改成功');
        handleDialogClose();
        getNursingPalnList();
      });
    } else {
      addNursingPlan(payload).then(() => {
        proxy.$modal.msgSuccess('新增成功');
        handleDialogClose();
        getNursingPalnList();
      });
    }
  });
}

// 排序步进
const stepSort = (step) => {
  const value = Number(formData.value.sortNo) || 1;
  formData.value.sortNo = Math.min(Math.max(value + step, 1), maxSort.value);
};

// 监听排序
const textBlurNo = () => {
  const data = Number(formData.value.sortNo);
  if (!data || data < 1) {
    formData.value.sortNo = 1;
  }
  if (data > maxSort.value) {
    formData.value.sortNo = maxSort.value;
  }
};

// 启用 / 禁用
const handleEnable = async (row) => {
  if (isLinked(row)) return;
  try {
    const status = row.status;
    const info = status === 0 ? '启用' : '禁用';
    const confirmMessage = `此操作将${info}该${row.planName}，是否继续？`;

    if (await proxy.$modal.confirm(confirmMessage)) {
      await planStatus({
        id: row.id,
        status: status === 0 ? 1 : 0,
      });
      getNursingPalnList();
      proxy.$modal.msgSuccess(`${info}成功`);
    }
  } catch (error) {
    // 用户取消时无需提示
  }
};

/** 删除按钮操作 */
function handleDelete(row) {
  if (isLinked(row)) return;
  proxy.$modal
    .confirm('此操作将删除该' + row.planName + '，是否继续？')
    .then(() => delNursingPlan(row.id))
    .then(() => {
      getNursingPalnList();
      proxy.$modal.msgSuccess('删除成功');
    })
    .catch(() => {});
}

// 查看
const handleLook = (row) => {
  resetFormData();
  lookVisible.value = true;
  getDetails(row.id);
};

const handleLookClose = () => {
  lookVisible.value = false;
};

onMounted(() => {
  getNursingPalnList();
  getAllProjectList();
});
</script>

<style src="./index.scss" lang="scss"></style>
