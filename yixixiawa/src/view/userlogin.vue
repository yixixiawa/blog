<template>
  <div>
<!--     登录层-->
    <form action="" class="login">
      <h2>登录</h2>
      <input type="text" placeholder="用户名">
      <input type="password" placeholder="密码">
      <button @click="userlogin">登录</button>
    </form>
  </div>
</template>

<script setup lang="ts">
//登录
import {login} from "../script/axios.ts";
// 登录完成验证是否存在token，然后放行
const userlogin = () => {
  login();
}

</script>

<style scoped lang="sass">
  .login
    width: 300px
    height: 300px
    background-color: #f0f0f0
    border-radius: 10px
    margin: 100px auto
    padding: 20px
    box-shadow: 0 0 10px #ccc
    text-align: center
    h2
      margin: 0 0 20px 0
    input
      width: 200px
      height: 30px
      margin: 10px 0
    button
      width: 200px
      height: 30px
      background-color: #f00
      color: #fff
      border: none
      border-radius: 5px
      cursor: pointer
      &:hover
        background-color: #f66

</style>