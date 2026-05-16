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
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
