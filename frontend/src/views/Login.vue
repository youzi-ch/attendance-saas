<template>
  <div class="login">
    <section class="login__brand">
      <div class="brand__logo"><span class="dot" /> 考勤审批 SaaS</div>
      <h1 class="brand__slogan">轻考勤 · 快审批</h1>
      <p class="brand__sub">为中小企业打造的多租户协同工作空间<br />注册即开通独立工作空间</p>
      <div class="brand__card">
        <div class="brand__stat"><b>5 分钟</b><span>开通企业</span></div>
        <div class="brand__stat"><b>多租户</b><span>数据隔离</span></div>
        <div class="brand__stat"><b>RBAC</b><span>三角色权限</span></div>
      </div>
    </section>

    <section class="login__form">
      <template v-if="mode === 'login'">
        <h2>欢迎回来</h2>
        <p class="form__tip">使用手机号登录您的工作空间</p>
        <el-form label-position="top" @submit.prevent="onLogin">
          <el-form-item>
            <el-input v-model="loginForm.phone" placeholder="手机号" :prefix-icon="Iphone" size="large" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="loginForm.password" type="password" placeholder="密码" :prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <AppButton block @click="onLogin">登 录</AppButton>
        </el-form>
        <p class="login__switch">还没有企业？<a @click="mode = 'register'">立即开通工作空间</a></p>
      </template>

      <template v-else>
        <h2>开通企业工作空间</h2>
        <p class="form__tip">填写信息，自动创建租户与管理员账号</p>
        <el-form label-position="top" @submit.prevent="onRegister">
          <el-form-item>
            <el-input v-model="regForm.companyName" placeholder="公司名称" :prefix-icon="OfficeBuilding" size="large" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.adminPhone" placeholder="管理员手机号" :prefix-icon="Iphone" size="large" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.password" type="password" placeholder="设置密码" :prefix-icon="Lock" size="large" show-password />
          </el-form-item>
          <el-form-item>
            <el-input v-model="regForm.smsCode" placeholder="短信验证码（演示填 000000）" :prefix-icon="Message" size="large" />
          </el-form-item>
          <AppButton block @click="onRegister">开通并进入</AppButton>
        </el-form>
        <p class="login__switch">已有账号？<a @click="mode = 'login'">去登录</a></p>
      </template>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Iphone, Lock, OfficeBuilding, Message } from '@element-plus/icons-vue'
import AppButton from '@/components/AppButton.vue'
import { useUserStore } from '@/store/user'
import { register as apiRegister } from '@/api/auth'

const router = useRouter()
const user = useUserStore()
const mode = ref('login')

const loginForm = reactive({ phone: '', password: '' })
const regForm = reactive({ companyName: '', adminPhone: '', password: '', smsCode: '' })

async function onLogin() {
  if (!loginForm.phone || !loginForm.password) {
    ElMessage.warning('请输入手机号和密码')
    return
  }
  try {
    await user.login({ ...loginForm })
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* 拦截器已提示 */ }
}

async function onRegister() {
  try {
    const data = await apiRegister({ ...regForm })
    user.setSession(data)
    ElMessage.success('开通成功')
    router.push('/dashboard')
  } catch (e) { /* 拦截器已提示 */ }
}
</script>

<style scoped>
.login { display: flex; min-height: 100vh; }
.login__brand {
  width: 520px;
  background: linear-gradient(135deg, var(--brand) 0%, var(--gold) 100%);
  color: #fff;
  padding: 64px 56px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.brand__logo { display: flex; align-items: center; gap: 10px; font-size: 18px; font-weight: 700; }
.brand__logo .dot { width: 16px; height: 16px; border-radius: 5px; background: #fff; opacity: .9; }
.brand__slogan { font-size: 40px; font-weight: 700; margin: 32px 0 12px; }
.brand__sub { font-size: 15px; line-height: 1.8; opacity: .92; }
.brand__card { display: flex; gap: 28px; margin-top: 40px; }
.brand__stat { display: flex; flex-direction: column; }
.brand__stat b { font-size: 20px; }
.brand__stat span { font-size: 12px; opacity: .85; }

.login__form { flex: 1; display: flex; flex-direction: column; justify-content: center; padding: 0 8% 0 8%; max-width: 520px; }
.login__form h2 { font-size: 26px; font-weight: 700; margin: 0 0 6px; color: var(--text-1); }
.form__tip { color: var(--text-2); margin: 0 0 24px; }
.login__form :deep(.el-input) { margin-bottom: 8px; }
.login__switch { color: var(--text-2); margin-top: 16px; text-align: center; }
.login__switch a { cursor: pointer; color: var(--brand-hover); font-weight: 600; }
</style>
