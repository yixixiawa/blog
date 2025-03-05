<template>
  <div class="bod">
    <!-- 用户后台登录页面 -->
    <form @submit.prevent="handleSubmit">
      <h1>用户登录</h1>
      <label for="username">用户名：</label>
      <input type="text" id="username" v-model="username" required>
      <label for="password">密码：</label>
      <input type="password" id="password" v-model="password" required>
      <button type="submit">登录</button>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { login } from '@/script/axios.ts';

const username = ref('');
const password = ref('');

const handleSubmit = async (event: Event) => {
  event.preventDefault();
  try {
    const response = await login({ username: username.value, password: password.value });
    console.log('Login successful:', response.data);
    // Handle successful login (e.g., redirect to another page)
  } catch (error) {
    console.error('Login failed:', error);
    // Handle login failure (e.g., show an error message)
  }
};
</script>

<style lang="sass">
.bod
  margin: 0
  padding: 0
  background-image: url("@/bgimage/light/lightimg2.jpg")
  background-size: cover
  width: 100%
  height: 100%
  position: absolute
  display: flex

h1
  color: white
  text-align: center
  margin-bottom: 20px
  font-size: 30px
  text-shadow: 2px 2px 2px black

form
  width: 50vh
  height: 50vh
  display: flex
  flex-direction: column
  justify-content: center
  backdrop-filter: blur(10px) brightness(125%)
  background-color: rgba(0, 0, 0, 0.5)
  border-radius: 10px
  margin: auto
  padding: 20px
  label
    font-size: 20px
    color: white
  input
    margin: 10px 0
    padding: 10px
    border-radius: 5px
    border: none
    outline: none
  button
    padding: 10px 20px
    border-radius: 5px
    border: none
    outline: none
    background-color: white
    color: black
    font-size: 20px
    cursor: pointer
    margin-top: 20px
    transition: all 0.5s
    &:hover
      background-color: black
      color: white
</style>