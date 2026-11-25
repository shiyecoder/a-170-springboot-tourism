// vite.config.js
import { defineConfig } from "file:///D:/2026-%E4%B8%8A%E5%8D%8A%E5%B9%B4/%E5%9F%BA%E4%BA%8ESpringBoot+Vue%E7%9A%84%E6%B2%B3%E5%8C%97%E7%9C%81%E6%97%85%E6%B8%B8/hebei-tourism-web/node_modules/vite/dist/node/index.js";
import vue from "file:///D:/2026-%E4%B8%8A%E5%8D%8A%E5%B9%B4/%E5%9F%BA%E4%BA%8ESpringBoot+Vue%E7%9A%84%E6%B2%B3%E5%8C%97%E7%9C%81%E6%97%85%E6%B8%B8/hebei-tourism-web/node_modules/@vitejs/plugin-vue/dist/index.mjs";
import AutoImport from "file:///D:/2026-%E4%B8%8A%E5%8D%8A%E5%B9%B4/%E5%9F%BA%E4%BA%8ESpringBoot+Vue%E7%9A%84%E6%B2%B3%E5%8C%97%E7%9C%81%E6%97%85%E6%B8%B8/hebei-tourism-web/node_modules/unplugin-auto-import/dist/vite.js";
import Components from "file:///D:/2026-%E4%B8%8A%E5%8D%8A%E5%B9%B4/%E5%9F%BA%E4%BA%8ESpringBoot+Vue%E7%9A%84%E6%B2%B3%E5%8C%97%E7%9C%81%E6%97%85%E6%B8%B8/hebei-tourism-web/node_modules/unplugin-vue-components/dist/vite.js";
import { ElementPlusResolver } from "file:///D:/2026-%E4%B8%8A%E5%8D%8A%E5%B9%B4/%E5%9F%BA%E4%BA%8ESpringBoot+Vue%E7%9A%84%E6%B2%B3%E5%8C%97%E7%9C%81%E6%97%85%E6%B8%B8/hebei-tourism-web/node_modules/unplugin-vue-components/dist/resolvers.js";
import { resolve } from "path";
var __vite_injected_original_dirname = "D:\\2026-\u4E0A\u534A\u5E74\\\u57FA\u4E8ESpringBoot+Vue\u7684\u6CB3\u5317\u7701\u65C5\u6E38\\hebei-tourism-web";
var vite_config_default = defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()]
    }),
    Components({
      resolvers: [ElementPlusResolver()]
    })
  ],
  resolve: {
    alias: {
      "@": resolve(__vite_injected_original_dirname, "src")
    }
  },
  server: {
    port: 5173,
    proxy: {
      "/api": {
        target: "http://localhost:8088",
        changeOrigin: true
      },
      "/upload": {
        target: "http://localhost:8088",
        changeOrigin: true
      }
    }
  }
});
export {
  vite_config_default as default
};
//# sourceMappingURL=data:application/json;base64,ewogICJ2ZXJzaW9uIjogMywKICAic291cmNlcyI6IFsidml0ZS5jb25maWcuanMiXSwKICAic291cmNlc0NvbnRlbnQiOiBbImNvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9kaXJuYW1lID0gXCJEOlxcXFwyMDI2LVx1NEUwQVx1NTM0QVx1NUU3NFxcXFxcdTU3RkFcdTRFOEVTcHJpbmdCb290K1Z1ZVx1NzY4NFx1NkNCM1x1NTMxN1x1NzcwMVx1NjVDNVx1NkUzOFxcXFxoZWJlaS10b3VyaXNtLXdlYlwiO2NvbnN0IF9fdml0ZV9pbmplY3RlZF9vcmlnaW5hbF9maWxlbmFtZSA9IFwiRDpcXFxcMjAyNi1cdTRFMEFcdTUzNEFcdTVFNzRcXFxcXHU1N0ZBXHU0RThFU3ByaW5nQm9vdCtWdWVcdTc2ODRcdTZDQjNcdTUzMTdcdTc3MDFcdTY1QzVcdTZFMzhcXFxcaGViZWktdG91cmlzbS13ZWJcXFxcdml0ZS5jb25maWcuanNcIjtjb25zdCBfX3ZpdGVfaW5qZWN0ZWRfb3JpZ2luYWxfaW1wb3J0X21ldGFfdXJsID0gXCJmaWxlOi8vL0Q6LzIwMjYtJUU0JUI4JThBJUU1JThEJThBJUU1JUI5JUI0LyVFNSU5RiVCQSVFNCVCQSU4RVNwcmluZ0Jvb3QrVnVlJUU3JTlBJTg0JUU2JUIyJUIzJUU1JThDJTk3JUU3JTlDJTgxJUU2JTk3JTg1JUU2JUI4JUI4L2hlYmVpLXRvdXJpc20td2ViL3ZpdGUuY29uZmlnLmpzXCI7aW1wb3J0IHsgZGVmaW5lQ29uZmlnIH0gZnJvbSAndml0ZSdcclxuaW1wb3J0IHZ1ZSBmcm9tICdAdml0ZWpzL3BsdWdpbi12dWUnXHJcbmltcG9ydCBBdXRvSW1wb3J0IGZyb20gJ3VucGx1Z2luLWF1dG8taW1wb3J0L3ZpdGUnXHJcbmltcG9ydCBDb21wb25lbnRzIGZyb20gJ3VucGx1Z2luLXZ1ZS1jb21wb25lbnRzL3ZpdGUnXHJcbmltcG9ydCB7IEVsZW1lbnRQbHVzUmVzb2x2ZXIgfSBmcm9tICd1bnBsdWdpbi12dWUtY29tcG9uZW50cy9yZXNvbHZlcnMnXHJcbmltcG9ydCB7IHJlc29sdmUgfSBmcm9tICdwYXRoJ1xyXG5cclxuZXhwb3J0IGRlZmF1bHQgZGVmaW5lQ29uZmlnKHtcclxuICBwbHVnaW5zOiBbXHJcbiAgICB2dWUoKSxcclxuICAgIEF1dG9JbXBvcnQoe1xyXG4gICAgICByZXNvbHZlcnM6IFtFbGVtZW50UGx1c1Jlc29sdmVyKCldXHJcbiAgICB9KSxcclxuICAgIENvbXBvbmVudHMoe1xyXG4gICAgICByZXNvbHZlcnM6IFtFbGVtZW50UGx1c1Jlc29sdmVyKCldXHJcbiAgICB9KVxyXG4gIF0sXHJcbiAgcmVzb2x2ZToge1xyXG4gICAgYWxpYXM6IHtcclxuICAgICAgJ0AnOiByZXNvbHZlKF9fZGlybmFtZSwgJ3NyYycpXHJcbiAgICB9XHJcbiAgfSxcclxuICBzZXJ2ZXI6IHtcclxuICAgIHBvcnQ6IDUxNzMsXHJcbiAgICBwcm94eToge1xyXG4gICAgICAnL2FwaSc6IHtcclxuICAgICAgICB0YXJnZXQ6ICdodHRwOi8vbG9jYWxob3N0OjgwODgnLFxyXG4gICAgICAgIGNoYW5nZU9yaWdpbjogdHJ1ZVxyXG4gICAgICB9LFxyXG4gICAgICAnL3VwbG9hZCc6IHtcclxuICAgICAgICB0YXJnZXQ6ICdodHRwOi8vbG9jYWxob3N0OjgwODgnLFxyXG4gICAgICAgIGNoYW5nZU9yaWdpbjogdHJ1ZVxyXG4gICAgICB9XHJcbiAgICB9XHJcbiAgfVxyXG59KVxyXG4iXSwKICAibWFwcGluZ3MiOiAiO0FBQThhLFNBQVMsb0JBQW9CO0FBQzNjLE9BQU8sU0FBUztBQUNoQixPQUFPLGdCQUFnQjtBQUN2QixPQUFPLGdCQUFnQjtBQUN2QixTQUFTLDJCQUEyQjtBQUNwQyxTQUFTLGVBQWU7QUFMeEIsSUFBTSxtQ0FBbUM7QUFPekMsSUFBTyxzQkFBUSxhQUFhO0FBQUEsRUFDMUIsU0FBUztBQUFBLElBQ1AsSUFBSTtBQUFBLElBQ0osV0FBVztBQUFBLE1BQ1QsV0FBVyxDQUFDLG9CQUFvQixDQUFDO0FBQUEsSUFDbkMsQ0FBQztBQUFBLElBQ0QsV0FBVztBQUFBLE1BQ1QsV0FBVyxDQUFDLG9CQUFvQixDQUFDO0FBQUEsSUFDbkMsQ0FBQztBQUFBLEVBQ0g7QUFBQSxFQUNBLFNBQVM7QUFBQSxJQUNQLE9BQU87QUFBQSxNQUNMLEtBQUssUUFBUSxrQ0FBVyxLQUFLO0FBQUEsSUFDL0I7QUFBQSxFQUNGO0FBQUEsRUFDQSxRQUFRO0FBQUEsSUFDTixNQUFNO0FBQUEsSUFDTixPQUFPO0FBQUEsTUFDTCxRQUFRO0FBQUEsUUFDTixRQUFRO0FBQUEsUUFDUixjQUFjO0FBQUEsTUFDaEI7QUFBQSxNQUNBLFdBQVc7QUFBQSxRQUNULFFBQVE7QUFBQSxRQUNSLGNBQWM7QUFBQSxNQUNoQjtBQUFBLElBQ0Y7QUFBQSxFQUNGO0FBQ0YsQ0FBQzsiLAogICJuYW1lcyI6IFtdCn0K
