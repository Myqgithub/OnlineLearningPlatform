<template>
  <div>
    <div class="header">
      个人信息
    </div>
    <div class="body">
      <el-form ref="formRef" :model="data.user" label-width="40%" id="infoForm">
        <div>账号信息</div>
        <el-form-item label="用户名：" prop="username">
          <span>{{ data.user.username }}</span>
        </el-form-item>
        <el-form-item label="电话：" prop="phone">
          <span>{{ data.user.phone }}</span>
        </el-form-item>
        <el-form-item label="邮箱：" prop="email">
          <el-input v-model="data.user.email" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="注册日期：" prop="createdAt">
          <span>{{ data.user.createdAt }}</span>
        </el-form-item>
        <div>个人信息</div>
        <el-form-item label="实名：" prop="realName">
          <el-input v-model="data.user.realName" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="性别：" prop="gender">
          <el-select
              v-model="data.user.gender"
              clearable
              placeholder="未设置"
              
          >
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="年龄：" prop="age">
          <el-input v-model="data.user.age" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="地区：" prop="region">
          <RegionDropdown>
            <RegionColumns v-model="data.region" separator="-" @change="regionChange"/>
          </RegionDropdown>
        </el-form-item>
        <el-form-item label="学校：" prop="school">
          <el-input v-model="data.user.school" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="学科：" prop="subject">
          <el-input v-model="data.user.subject" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="教龄：" prop="years">
          <el-input v-model="data.user.years" placeholder="未填写" />
        </el-form-item>
        <el-form-item label="职称：" prop="title">
          <el-select size="large" style="width: 100%" v-model="data.user.title" placeholder="您的职称"
                     clearable="true">
            <el-option value="正高级教师" label="正高级教师"></el-option>
            <el-option value="高级教师" label="高级教师"></el-option>
            <el-option value="一级教师" label="一级教师"></el-option>
            <el-option value="二级教师" label="二级教师"></el-option>
            <el-option value="三级教师" label="三级教师"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="介绍：" prop="description">
          <el-input v-model="data.user.description" :rows="2" type="textarea" placeholder="无" />
        </el-form-item>
        <el-button type="primary" @click="update">确认修改</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {reactive, ref} from "vue";
import {RegionColumns, RegionDropdown} from "v-region";
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import {onBeforeRouteUpdate} from "vue-router";

const formRef = ref(null)

const data = reactive({
  user: null,
  region: {
    province: null,
    city: null,
    area: null
  },
})

const loadInfo = () => {
  request.get('/api/teacher/loadInfo').then(res => {
    if (res.code === 200) {
      data.user = res.data
      data.region.province = data.user.province
      data.region.city = data.user.city
      data.region.area = data.user.area
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(error => {
    ElMessage.error(error)
  })
}
loadInfo()
onBeforeRouteUpdate((to, from) => {
  loadInfo()
})

const regionChange = () => {
  data.user.province = data.region.province;
  data.user.city = data.region.city;
  data.user.area = data.region.area;
}

const update = () => {
  request.post('/api/teacher/updateInfo', data.user).then(res => {
    if (res.code === 200) {
      ElMessage.success("更新成功")
      loadInfo()
    } else {
      ElMessage.error(res.msg)
    }
  }).catch(error => {
    console.error(error)
  })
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
  width: 40%;
  margin-top: 30px;
  margin-left: 30px;

}

#infoForm>>>.el-form-item__label {
  font-size: 18px;
}

span {
  font-size: 18px;
}
</style>