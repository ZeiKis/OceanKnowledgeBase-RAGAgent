import { createRouter, createWebHistory } from "vue-router";
import ChatView from "../views/ChatView.vue";
import AboutView from "../views/AboutView.vue";
import BookManageView from "../views/BookManageView.vue";
import CategoryManageView from "../views/CategoryManageView.vue";
import KnowledgeManageView from "../views/KnowledgeManageView.vue";
import ImageRecognitionView from "../views/ImageRecognitionView.vue";
import LoginView from "../views/LoginView.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      name: "chat",
      component: ChatView,
    },
    {
      path: "/login",
      name: "login",
      component: LoginView,
    },
    {
      path: "/about",
      name: "about",
      component: AboutView,
    },
    {
      path: "/books",
      name: "books",
      component: BookManageView,
    },
    {
      path: "/knowledge",
      name: "knowledge",
      component: KnowledgeManageView,
    },
    {
      path: "/image-qa",
      name: "image-qa",
      component: ImageRecognitionView,
    },
    {
      path: "/categories",
      name: "categories",
      component: CategoryManageView,
    },
  ],
});

export default router;
