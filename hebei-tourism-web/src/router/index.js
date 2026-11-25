import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/Register.vue')
  },
  {
    path: '/forgot',
    name: 'ForgotPassword',
    component: () => import('@/views/login/ForgotPassword.vue')
  },
  // 游客端路由
  {
    path: '/',
    component: () => import('@/views/layout/TouristLayout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('@/views/tourist/Home.vue') },
      { path: 'scenic', name: 'ScenicList', component: () => import('@/views/tourist/ScenicList.vue') },
      { path: 'scenic/:id', name: 'ScenicDetail', component: () => import('@/views/tourist/ScenicDetail.vue') },
      { path: 'news', name: 'NewsList', component: () => import('@/views/tourist/NewsList.vue') },
      { path: 'news/:id', name: 'NewsDetail', component: () => import('@/views/tourist/NewsDetail.vue') },
      { path: 'order/create', name: 'OrderCreate', component: () => import('@/views/tourist/OrderCreate.vue') },
      { path: 'my/orders', name: 'MyOrders', component: () => import('@/views/tourist/MyOrders.vue') },
      { path: 'my/collections', name: 'MyCollections', component: () => import('@/views/tourist/MyCollections.vue') },
      { path: 'my/plan', name: 'TravelPlan', component: () => import('@/views/tourist/TravelPlan.vue') },
      { path: 'my/complaints', name: 'MyComplaints', component: () => import('@/views/tourist/MyComplaints.vue') },
      { path: 'my/messages', name: 'TouristMessages', component: () => import('@/views/tourist/MyMessages.vue') },
      { path: 'my/profile', name: 'TouristProfile', component: () => import('@/views/tourist/Profile.vue') },
      {
        path: 'ai',
        component: () => import('@/views/tourist/AIAssistant.vue'),
        children: [
          { path: '', redirect: '/ai/recommend' },
          { path: 'recommend', name: 'AIRecommend', component: () => import('@/views/tourist/AIRecommend.vue') },
          { path: 'guide', name: 'AIGuide', component: () => import('@/views/tourist/AIGuide.vue') },
          { path: 'chat', name: 'AIChat', component: () => import('@/views/tourist/AIChat.vue') }
        ]
      }
    ]
  },
  // 商家端路由
  {
    path: '/merchant',
    component: () => import('@/views/layout/MerchantLayout.vue'),
    redirect: '/merchant/dashboard',
    children: [
      { path: 'dashboard', name: 'MerchantDashboard', component: () => import('@/views/merchant/Dashboard.vue') },
      { path: 'shop', name: 'ShopInfo', component: () => import('@/views/merchant/ShopInfo.vue') },
      { path: 'products', name: 'ProductList', component: () => import('@/views/merchant/ProductList.vue') },
      { path: 'product/edit/:id?', name: 'ProductEdit', component: () => import('@/views/merchant/ProductEdit.vue') },
      { path: 'orders', name: 'MerchantOrders', component: () => import('@/views/merchant/OrderList.vue') },
      { path: 'reviews', name: 'MerchantReviews', component: () => import('@/views/merchant/ReviewList.vue') },
      { path: 'messages', name: 'MerchantMessages', component: () => import('@/views/merchant/Messages.vue') },
      { path: 'profile', name: 'MerchantProfile', component: () => import('@/views/merchant/Profile.vue') }
    ]
  },
  // 管理员端路由
  {
    path: '/admin',
    component: () => import('@/views/layout/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'merchants', name: 'MerchantAudit', component: () => import('@/views/admin/MerchantAudit.vue') },
      { path: 'reviews', name: 'ReviewModeration', component: () => import('@/views/admin/ReviewModeration.vue') },
      { path: 'news', name: 'NewsManagement', component: () => import('@/views/admin/NewsManagement.vue') },
      { path: 'news/edit/:id?', name: 'NewsEdit', component: () => import('@/views/admin/NewsEdit.vue') },
      { path: 'complaints', name: 'ComplaintManagement', component: () => import('@/views/admin/ComplaintManagement.vue') },
      { path: 'scenic', name: 'ScenicManagement', component: () => import('@/views/admin/ScenicManagement.vue') },
      { path: 'scenic/edit/:id?', name: 'ScenicEdit', component: () => import('@/views/admin/ScenicEdit.vue') },
      { path: 'users', name: 'UserManagement', component: () => import('@/views/admin/UserManagement.vue') },
      { path: 'messages', name: 'AdminMessages', component: () => import('@/views/admin/Messages.vue') },
      { path: 'profile', name: 'AdminProfile', component: () => import('@/views/admin/Profile.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const publicPages = ['/login', '/register', '/forgot']
  const isPublic = publicPages.includes(to.path)

  if (!token && !isPublic) {
    // 允许访问游客首页和列表页
    const touristPublicPages = ['/home', '/scenic', '/news']
    const isTouristPublic = touristPublicPages.some(p => to.path.startsWith(p))
    if (isTouristPublic || to.path === '/') {
      next()
    } else {
      next('/login')
    }
  } else {
    // 检查角色权限
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (to.path.startsWith('/admin') && userInfo.role !== 'ADMIN') {
      next('/home')
    } else if (to.path.startsWith('/merchant') && userInfo.role !== 'MERCHANT') {
      next('/home')
    } else {
      next()
    }
  }
})

export default router
