import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../view/Login.vue'
import RegisterView from '../view/Register.vue'
import HomeView from '../view/Home.vue'
import OrderView from '../view/Order.vue'
import CheckoutView from '../view/Checkout.vue'
import AddDishView from '../view/AddDish.vue'
import AddSeatView from '../view/AddSeat.vue'
import SettingsView from '../view/Settings.vue'
import SeatDetailView from '../view/SeatDetail.vue'
import BillsView from '../view/Bills.vue'
import BillDetailView from '../view/BillDetail.vue'
import CommentsView from '../view/Comments.vue'
import ManageView from '../view/Manage.vue'

const routes = [
    {
        path: '/',
        redirect: '/home'
    },
    {
        path: '/home',
        name: 'Home',
        component: HomeView
    },
    {
        path: '/login',
        name: 'Login',
        component: LoginView
    },
    {
        path: '/register',
        name: 'Register',
        component: RegisterView
    },
    {
        path: '/order',
        name: 'Order',
        component: OrderView
    },
    {
        path: '/checkout',
        name: 'Checkout',
        component: CheckoutView
    },
    {
        path: '/add-dish',
        name: 'AddDish',
        component: AddDishView
    },
    {
        path: '/add-seat',
        name: 'AddSeat',
        component: AddSeatView
    },
    {
        path: '/settings',
        name: 'Profile',
        component: SettingsView
    },
    {
        path: '/seat-detail',
        name: 'SeatDetail',
        component: SeatDetailView
    },
    {
        path: '/bills',
        name: 'Bills',
        component: BillsView
    },
    {
        path: '/bill-detail/:id',
        name: 'BillDetail',
        component: BillDetailView
    },
    {
        path: '/comments',
        name: 'Comments',
        component: CommentsView
    },
    {
        path: '/manage',
        name: 'Manage',
        component: ManageView
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
