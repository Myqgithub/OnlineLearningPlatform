import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/manager',
      component: () => import('@/views/Manager.vue'),
      redirect: '/manager/home',
      children: [
        { path: 'home', component: () => import('@/views/manager/Home.vue')},
        { path: 'admin', component: () => import('@/views/manager/Admin.vue')},
        { path: 'user', component: () => import('@/views/manager/User.vue')},
      ]
    },
    {
      path: '/student',
      component: () => import('@/views/Index.vue'),
      redirect: '/student/home',
      children: [
        { path: 'home', component: () => import('@/views/pages/HomeCenter.vue')},
        { path: 'info', component: () => import('@/views/pages/PersonalCenter.vue')},
        { path: 'resource', component: () => import('@/views/pages/ResourceCenter.vue') },
        {
          path: 'resource/fileDetail/:id',
          name: 'FileDetail',
          component: () => import('@/views/details/FileDetail.vue'),
          props: true
        },
        {
          path: 'resource/exerciseDetail/:id',
          name: 'ExerciseDetail',
          component: () => import('@/views/details/ExerciseDetail.vue'),
          props: true
        },
        {
          path: 'resource/courseDetail/:id',
          name: 'CourseDetail',
          component: () => import('@/views/details/CourseDetail.vue'),
          props: true
        },
        {
          path: '/player',
          name: 'VideoPlayer',
          component: () => import('@/components/VideoPlayer.vue')
        },
        { path: 'teachers', component: () => import('@/views/pages/TeacherCenter.vue') },
        {
          path: 'teachers/teacherDetail/:id',
          name: 'TeacherDetail',
          component: () => import('@/views/details/TeacherDetail.vue'),
          props: true
        },
        { path: 'learnCenter', component: () => import('@/views/pages/LearnCenter.vue') },
        { path: 'chat', component: () => import('@/views/pages/ChatCenter.vue') },
        { path: 'preference', component: () => import('@/views/pages/PreferenceProfile.vue') }
      ]
    },
    {
      path: '/exercise/set/:setId',
      name: 'ExerciseMain',
      component: () => import('@/views/Exercise/Main.vue'),
      meta: { title: '习题集答题' }
    },
    {
      path: '/teacher',
      component: () => import('@/views/Teacher/Main.vue'),
      redirect: '/teacher/home',
      children: [
        { path: 'home', component: () => import('@/views/Teacher/Home.vue')},
        { path: 'upload', component: () => import('@/views/Teacher/Upload.vue')},
        { path: 'uploadExercise', component: () => import('@/views/Teacher/ExerciseSetCreate.vue')},
        { path: 'uploadCourse', component: () => import('@/views/Teacher/CourseCreate.vue')},
        { path: 'statistic', component: () => import('@/views/Teacher/Statistic.vue')},
        { path: 'info', component: () => import('@/views/Teacher/Info.vue')},
      ]
    },
    {
      path: '/admin',
      component: () => import('@/views/Admin/Main.vue'),
      redirect: '/admin/home',
      children: [
        { path: 'home', component: () => import('@/views/Admin/Home.vue')},
        { path: 'manage', component: () => import('@/views/Admin/Manage.vue')},
        { path: 'statistic', component: () => import('@/views/Admin/Statistic.vue')},
        { path: 'info', component: () => import('@/views/Admin/Info.vue')},
      ]
    },
    { path: '/login', component: () => import('@/views/Index/Login.vue') },
    { path: '/studentRegister', component: () => import('@/views/Index/StudentRegister.vue') },
    { path: '/teacherRegister', component: () => import('@/views/Index/TeacherRegister.vue') },
    { path: '/findBack', component: () => import('@/views/Index/FindBack.vue') }
  ],
  scrollBehavior(to, from, savedPosition) {
    return { top: 0, left: 0 }
  }
})

export default router
