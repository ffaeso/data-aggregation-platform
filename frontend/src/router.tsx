import {createRootRoute, createRoute, createRouter, Outlet} from '@tanstack/react-router'
import LoginPage from "./pages/LoginPage.tsx";

const rootRoute = createRootRoute({
  component: () => <Outlet/>
})

const loginRoute = createRoute({
  getParentRoute: () => rootRoute,
  path: '/login',
  component: LoginPage,
})

const routeTree = rootRoute.addChildren([loginRoute])

export const router = createRouter({routeTree})
