<template>
  <main class="login-page">
    <section class="login-intro">
      <div class="login-brand">
        <v-icon icon="mdi-account-group-outline" size="32" /> HR Portal
      </div>
      <h1>Your work.<br />Your time.<br />One place.</h1>
      <p>
        Manage your profile, plan your time off, and stay connected with your
        team.
      </p>
      <span>Employee workspace</span>
    </section>
    <section class="login-panel">
      <v-form class="login-form" @submit.prevent="signIn"
        ><p class="portal-eyebrow">WELCOME BACK</p>
        <h2>Sign in to your workspace</h2>
        <p class="portal-muted">Use the account provided by your company.</p>
        <v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
          error
        }}</v-alert
        ><v-text-field
          v-model="username"
          label="Username"
          autocomplete="username"
          variant="outlined"
          :disabled="busy"
        /><v-text-field
          v-model="password"
          label="Password"
          type="password"
          autocomplete="current-password"
          variant="outlined"
          :disabled="busy"
        /><v-btn
          block
          size="large"
          color="primary"
          type="submit"
          :loading="busy"
          :disabled="!username.trim() || !password"
          >Sign in <v-icon end icon="mdi-arrow-right"
        /></v-btn>
        <p class="login-help">
          Need an account or help signing in? Contact your administrator.
        </p></v-form
      >
    </section>
  </main>
</template>
<script setup lang="ts">
import { ref } from "vue";
import { useRouter, useRoute } from "vue-router";
import { useAuthStore } from "@/stores/auth";
import { errorMessage } from "@/api/axios";
const auth = useAuthStore(),
  router = useRouter(),
  route = useRoute(),
  username = ref(""),
  password = ref(""),
  busy = ref(false),
  error = ref("");
async function signIn() {
  busy.value = true;
  error.value = "";
  try {
    await auth.login(username.value.trim(), password.value);
    const redirect =
      typeof route.query.redirect === "string" &&
      route.query.redirect.startsWith("/") &&
      !route.query.redirect.startsWith("//")
        ? route.query.redirect
        : "/";
    await router.push(redirect);
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    busy.value = false;
  }
}
</script>
<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr 1fr;
}
.login-intro {
  background: #174d4e;
  color: white;
  padding: 60px 12%;
  display: flex;
  flex-direction: column;
  justify-content: center;
}
.login-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 700;
  font-size: 22px;
  margin-bottom: 72px;
}
.login-intro h1 {
  font-size: clamp(42px, 5vw, 70px);
  line-height: 1.12;
  letter-spacing: -2px;
  margin: 0 0 28px;
}
.login-intro p {
  max-width: 360px;
  line-height: 1.8;
  color: #c0d7d7;
}
.login-intro > span {
  margin-top: 60px;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 3px;
  color: #9cbebe;
}
.login-panel {
  display: grid;
  place-items: center;
  padding: 40px;
}
.login-form {
  width: min(100%, 400px);
}
.login-form h2 {
  font-size: 28px;
  line-height: 1.3;
  margin: 12px 0;
}
.login-form > .portal-muted {
  margin-bottom: 32px;
}
.login-help {
  font-size: 12px;
  line-height: 1.7;
  color: #77858a;
  margin-top: 24px;
}
@media (max-width: 760px) {
  .login-page {
    grid-template-columns: 1fr;
  }
  .login-intro {
    padding: 24px 32px;
  }
  .login-brand {
    margin: 0;
  }
  .login-intro h1,
  .login-intro p,
  .login-intro > span {
    display: none;
  }
  .login-panel {
    padding: 40px 24px;
    align-items: start;
  }
}
</style>
