<template>
  <div>
    <div class="header">
      用户管理
    </div>
    <div class="body">
      <el-select v-model="selectedRole" placeholder="按角色筛选" clearable style="margin-bottom: 16px;">
        <el-option label="学生" value="student"></el-option>
        <el-option label="教师" value="teacher"></el-option>
        <el-option label="管理员" value="admin"></el-option>
      </el-select>
      <el-button type="primary" @click="loadUsers">查询</el-button>
      <el-button type="success" @click="openAddDialog">添加管理员</el-button>
      <el-table :data="userList" highlight-current-row style="width: 100%" height="250">
        <el-table-column label="基本信息">
          <el-table-column prop="userId" label="用户id" sortable width="100" align="center"/>
          <el-table-column prop="role" label="身份" sortable width="100" align="center" />
          <el-table-column prop="username" label="用户名" width="100" align="center" />
          <el-table-column prop="phone" label="电话号码" width="100" align="center" />
          <el-table-column prop="email" label="邮箱" width="100" align="center" />
          <el-table-column prop="realName" label="实名" sortable width="100" align="center" />
          <el-table-column prop="gender" label="性别" sortable width="100" align="center" />
          <el-table-column prop="age" label="年龄" sortable width="100" align="center" />
          <el-table-column label="地址" sortable width="100" align="center" >
            <template #default="{ row }">
              <RegionText
                  v-model="row.region"
                  separator="-"
              />
            </template>
          </el-table-column>
          <el-table-column label="账号信息">
            <el-table-column prop="createdAt" label="注册时间" sortable width="100" align="center"
                             :formatter="row => row.createdAt ? row.createdAt.split('T')[0] : '--'"
            />
            <el-table-column prop="updatedAt" label="修改时间" sortable width="100" align="center"
                             :formatter="row => row.updatedAt ? row.updatedAt.split('T')[0] : '--'"
            />
          </el-table-column>
        </el-table-column>
        <el-table-column label="学生信息">
          <el-table-column prop="schoolStudent" label="就读学校" sortable width="100" align="center" />
          <el-table-column prop="grade" label="年级" sortable width="100" align="center" />
        </el-table-column>
        <el-table-column label="教师信息">
          <el-table-column prop="schoolTeacher" label="就职学校" sortable width="100" align="center" />
          <el-table-column prop="subject" label="授课学科" sortable width="100" align="center" />
          <el-table-column prop="years" label="教龄" sortable width="100" align="center" />
          <el-table-column prop="title" label="职称" sortable width="100" align="center" />
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="deleteUser(row.userId)" >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
      <el-dialog
          v-model="dialogVisible"
          :title="dialogTitle"
          width="500px"
          :close-on-click-modal="false"
          @close="resetForm"
      >
        <el-form
            ref="formRef"
            :model="data.form"
            :rules="data.rules"
            label-width="100px"
            label-position="right"
            style="width: 100%; padding: 5% 5%;"
        >
          <el-form-item label="用户名：" prop="username">
            <el-input v-model="data.form.username" :disabled="isEdit" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="电话号码：" prop="phone">
            <el-input v-model="data.form.phone" :disabled="isEdit" placeholder="请输入电话号码" />
          </el-form-item>
          <el-form-item v-if="!isEdit" label="密码：" prop="password">
            <el-input
                v-model="data.form.password"
                type="password"
                show-password
                placeholder="请输入密码"
            />
            <password-meter :password="data.form.password" @score="onScore"/>
            <span v-if="data.form.password && data.score === 0" style="color: #f95e68">非常弱</span>
            <span v-if="data.score === 1" style="color: #fb964d">弱</span>
            <span v-if="data.score === 2" style="color: #fdd244">中等</span>
            <span v-if="data.score === 3" style="color: #b0dc53">强</span>
            <span v-if="data.score === 4" style="color: #35cc62">非常强</span>
          </el-form-item>
          <el-form-item label="邮箱：" prop="email">
            <el-input v-model="data.form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="实名：" prop="realName">
            <el-input v-model="data.form.realName" placeholder="请输入实名" />
          </el-form-item>
          <el-form-item label="性别：" prop="gender">
            <el-select
                v-model="data.form.gender"
                clearable
                placeholder="请选择"
            >
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
          <el-form-item label="年龄：" prop="age">
            <el-input v-model="data.form.age" placeholder="请输入年龄" />
          </el-form-item>
          <el-form-item label="地区：" prop="region">
            <RegionDropdown>
              <RegionColumns v-model="data.region" separator="-" @change="regionChange"/>
            </RegionDropdown>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">
            {{ isEdit ? '保存修改' : '确定添加' }}
          </el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {RegionColumns, RegionDropdown, RegionText} from 'v-region';
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import {onBeforeRouteUpdate} from "vue-router";
import PasswordMeter from "vue-simple-password-meter";


const userList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRole = ref(null)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const dialogTitle = ref('添加管理员')

const data = reactive({
  form: {
    userId: null,
    username: null,
    phone: null,
    email: null,
    password: null,
    realName: null,
    gender: null,
    age: null,
    province: null,
    city: null,
    area: null,
    schoolTeacher: null,
    subject: null,
    years: null,
    title: null,
    schoolStudent: null,
    grade: null
  },
  region: {
    province: null,
    city: null,
    area: null
  },
  score: null,
  rules: {
    username: [
      {required: true, message: '请输入用户名', trigger: 'blur'},
    ],
    phone: [
      {required: true, message: '请输入电话号码', trigger: 'blur'},
    ],
    password: [
      {required: true, message: '请输入密码', trigger: ['blur', 'change']},
    ],
  }
})

const loadUsers = () => {
  request.get('/api/admin/loadUsers', {
    params: {
      page: currentPage.value || 1,
      size: pageSize.value || 10,
      role: selectedRole.value || null
    }
  })
      .then(res => {
        if (res.code === 200) {
          userList.value = res.data.map(user => {
            user.region = {
              province: user.province || '',
              city: user.city || '',
              area: user.area || ''
            }
            return user
          })
          total.value = res.data?.length || 0
        } else {
          ElMessage.error(res.msg || '加载失败')
          userList.value = []
        }
      })
      .catch(err => {
        ElMessage.error(err.message || '网络错误')
        userList.value = []
      })
}
loadUsers()
const handleSizeChange = (val) => {
  pageSize.value = val
  loadUsers()
}
const handleCurrentChange = (val) => {
  currentPage.value = val
  loadUsers()
}
onBeforeRouteUpdate((to, from) => {
  loadUsers()
})

const deleteUser = (userId) => {
  request.post('/api/admin/deleteUser', { userId }).then(res => {
    if (res.code === 200) {
      ElMessage.success("删除成功")
      loadUsers()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(error => {
    console.error(error)
  })
}

const openAddDialog = () => {
  isEdit.value = false
  dialogTitle.value = '添加管理员'
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑用户'
  Object.assign(data.form, {
    userId: row.userId,
    username: row.username,
    phone: row.phone,
    email: row.email,
    realName: row.realName,
    gender: row.gender,
    age: row.age,
    province: row.province,
    city: row.city,
    area: row.area,
    schoolTeacher: row.schoolTeacher,
    subject: row.subject,
    years: row.years,
    title: row.title,
    schoolStudent: row.schoolStudent,
    grade: row.grade
  })
  Object.assign(data.region, {
    province: row.province,
    city: row.city,
    area: row.area
  })
  dialogVisible.value = true
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  data.score = null
  data.region = {
    province: null,
        city: null,
        area: null
  }
  // 重置 reactive 对象
  Object.assign(data.form, {
    userId: null,
    username: null,
    phone: null,
    email: null,
    password: null,
    realName: null,
    gender: null,
    age: null,
    province: null,
    city: null,
    area: null,
    schoolTeacher: null,
    subject: null,
    years: null,
    title: null,
    schoolStudent: null,
    grade: null
  })
}

const submitForm = () => {
  formRef.value.validate((valid =>{
    if(valid){
      if(isEdit.value){
        request.post('/api/admin/updateUser', data.form).then(res => {
          if (res.code === 200) {
            ElMessage.success("更新成功")
            dialogVisible.value = false
            resetForm()
            loadUsers()
          } else {
            ElMessage.error(res.msg)
          }
        }).catch(error => {
          console.error(error)
        })
      }else{
        //if (data.score < 2) {
        //  ElMessage.error("密码过于简单")
        //  return
        //}
        request.post('/api/admin/insertAdmin', data.form).then(res => {
          if (res.code === 200) {
            ElMessage.success("添加成功")
            dialogVisible.value = false
            resetForm()
            loadUsers()
          } else {
            ElMessage.error(res.msg)
          }
        }).catch(error => {
          console.error(error)
        })
      }
    }
  })).catch(error => {
    console.error(error)
  })
}

const onScore = (payload) => {
  data.score = payload.score
}

const regionChange = () => {
  data.form.province = data.region.province;
  data.form.city = data.region.city;
  data.form.area = data.region.area;
}

</script>

<style scoped>
.header {
  width: 100%;
  height: 10%;
  text-align: center;
  line-height: 64px;
  font-size: 20px;
  font-weight: 800;
  border-bottom: 1px solid #e3e3e3;
}

.body {
  width: 100%;
  margin: auto;
  margin-top: 30px;
}

.el-dialog .el-form-item .el-input,
.el-dialog .el-form-item .el-select {
  width: 100%;
}


</style>