<template>
  <div class="footer">
    <keep-alive>
      <div class="footer-ct">
        <h4 class="footer-title">
          <span>友情链接</span>
        </h4>
        <div class="b-foot">
          <section class="fl b-foot-link">
            <section class="b-f-link">
              <a href="https://gaokao.chsi.com.cn/" title="阳光高考" target="_blank">阳光高考</a>
              <a href="https://www.chsi.com.cn/" title="学信网" target="_blank">学信网</a>
              <a href="https://www.sdu.edu.cn/" title="山东大学" target="_blank">山东大学</a>
              <a href="https://www.sc.sdu.edu.cn/" title="山东大学软件学院" target="_blank">山东大学软件学院</a>
            </section>
          </section>
        </div>
      </div>
    </keep-alive>
  </div>
</template>

<script>
export default {
  name: "footer-common",
};
</script>

<style lang="scss" scoped>
.footer {
  background-color: #3d4553;
  border-top-width: 5px;
  border-top-style: solid;
  color: rgb(56, 95, 211);
  width: 100%;
  overflow: hidden;
  padding: 30px 0 10px;
}
.footer-ct {
  color: #999;
  width: 1200px;
  margin: 0 auto;
  position: relative;
  letter-spacing: 2px;
}
.footer-title {
  font-size: 20px;
}
.b-foot {
  font-size: 16px;
  border-top: 1px solid #393939;
  padding: 20px 0 40px 0;
  margin-top: 30px;
  line-height: 25px;
  .b-foot-link {
    .b-f-link {
      color: #fffdef;
      a {
        color: #fffdef;
        display: block;
        margin: 0 10px 5px;
        display: inline-block;
        vertical-align: middle;
        &:first-child {
          margin-left: 0px;
        }
      }
    }
  }
  section {
    max-width: 1000px;
  }
  aside {
    img {
      width: 100px;
    }
  }
}
</style>
