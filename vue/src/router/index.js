import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {path: '/',redirect:'/manager/home' },

    {
      path: '/manager', component:()=> import ('../views/manager.vue'),
      children:[
        {
          path: '/manager/information',
          name: '/个人信息',
          component: () => import('@/views/information.vue') // 确保路径正确
        },
        {
          path: '/manager/password',
          name: '/密码修改',
          component: () => import('@/views/password.vue')
        },

        {
          path: '/manager/admin',
          name: '/党员信息管理/党员信息',
          component: () => import('@/views/Admin.vue')
        },
        {
          path: '/manager/notice',
          name: '/党员信息管理/系统公告',
          component: () => import('@/views/Notice.vue')
        },
        {
          path: 'home',
          component: () => import('@/views/Home.vue')
        },
        {
          path: 'about',
          name: '/党员信息管理/党员发展',
          component: () => import('@/views/about.vue')
        },
        {
          path: 'study',
          name: '/学习资料库/学习资料查询',
          component: () => import('@/views/study.vue')
        },
        {
          path: 'zbxq',
          name: '/支部详情',
          component: () => import('@/views/zbxq.vue')
        },
        {
          path: 'activity',
          name: '/党建活动/活动详情',
          component: () => import('@/views/Activity.vue')
        },
        {
          path: 'active',
          name: '/党建活动/活动信息',
          component: () => import('@/views/active.vue')
        },
      ]
    },
    {
      path: '/notFound',
      component: () => import('@/views/404.vue')
    },
    {
      path: '/login',
      component: () => import('@/views/login.vue')
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/notFound'
    }
  ]
})

export default router
