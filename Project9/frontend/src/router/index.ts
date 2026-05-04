import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'DataLine' }
      },
      {
        path: 'vehicle',
        name: 'Vehicle',
        meta: { title: '车辆管理', icon: 'Van' },
        children: [
          {
            path: 'owner',
            name: 'OwnerList',
            component: () => import('@/views/vehicle/owner.vue'),
            meta: { title: '车主档案' }
          },
          {
            path: 'list',
            name: 'VehicleList',
            component: () => import('@/views/vehicle/list.vue'),
            meta: { title: '车辆档案' }
          }
        ]
      },
      {
        path: 'brand',
        name: 'Brand',
        meta: { title: '品牌管理', icon: 'Collection' },
        children: [
          {
            path: 'list',
            name: 'BrandList',
            component: () => import('@/views/brand/list.vue'),
            meta: { title: '品牌列表' }
          },
          {
            path: 'model',
            name: 'ModelList',
            component: () => import('@/views/brand/model.vue'),
            meta: { title: '车型列表' }
          }
        ]
      },
      {
        path: 'parts',
        name: 'Parts',
        meta: { title: '配件管理', icon: 'Goods' },
        children: [
          {
            path: 'category',
            name: 'PartsCategory',
            component: () => import('@/views/parts/category.vue'),
            meta: { title: '配件分类' }
          },
          {
            path: 'list',
            name: 'PartsList',
            component: () => import('@/views/parts/list.vue'),
            meta: { title: '配件库存' }
          }
        ]
      },
      {
        path: 'repair',
        name: 'Repair',
        meta: { title: '维修管理', icon: 'Tools' },
        children: [
          {
            path: 'item',
            name: 'RepairItem',
            component: () => import('@/views/repair/item.vue'),
            meta: { title: '维修项目' }
          },
          {
            path: 'order',
            name: 'RepairOrder',
            component: () => import('@/views/repair/order.vue'),
            meta: { title: '维修工单' }
          },
          {
            path: 'record',
            name: 'RepairRecord',
            component: () => import('@/views/repair/record.vue'),
            meta: { title: '维修记录' }
          }
        ]
      },
      {
        path: 'maintain',
        name: 'Maintain',
        meta: { title: '保养管理', icon: 'Calendar' },
        children: [
          {
            path: 'package',
            name: 'MaintainPackage',
            component: () => import('@/views/maintain/package.vue'),
            meta: { title: '保养套餐' }
          },
          {
            path: 'reminder',
            name: 'MaintainReminder',
            component: () => import('@/views/maintain/reminder.vue'),
            meta: { title: '保养提醒' }
          }
        ]
      },
      {
        path: 'employee',
        name: 'Employee',
        meta: { title: '员工管理', icon: 'User' },
        children: [
          {
            path: 'list',
            name: 'EmployeeList',
            component: () => import('@/views/employee/list.vue'),
            meta: { title: '员工列表' }
          }
        ]
      },
      {
        path: 'log',
        name: 'Log',
        meta: { title: '日志管理', icon: 'Document' },
        children: [
          {
            path: 'operation',
            name: 'OperationLog',
            component: () => import('@/views/log/operation.vue'),
            meta: { title: '操作日志' }
          }
        ]
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 汽车维修保养管理系统` : '汽车维修保养管理系统'
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
