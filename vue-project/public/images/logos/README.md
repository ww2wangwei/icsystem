# Logo 图片目录

本目录用于存放各高校和企业的logo图片。

## 文件命名规范

### 中国高校Logo
- `szpt-logo.png` - 深圳职业技术学院Logo
- `bjdz-logo.png` - 北京电子科技职业学院Logo  
- `shjt-logo.png` - 上海交通职业技术学院Logo

### 中资企业Logo
- `cscec-logo.png` - 中建集团Logo
- `huawei-logo.png` - 华为Logo
- `byd-logo.png` - 比亚迪Logo

### 印尼高校Logo
- `ui-logo.png` - 印尼大学Logo
- `itb-logo.png` - 万隆理工学院Logo
- `ugm-logo.png` - 加札马达大学Logo

## 图片要求

- 格式：PNG（推荐）或JPG
- 尺寸：建议200x200像素或更高
- 背景：透明背景（PNG）或白色背景
- 文件大小：建议小于500KB

## 备用显示

当logo图片无法加载时，系统会自动显示文字缩写作为备用方案：
- 深职院、北电科、上交职（中国高校）
- 中建、华为、比亚迪（中资企业）
- UI、ITB、UGM（印尼高校）

## 使用方法

在HTML中使用以下代码结构：

```html
<div class="w-20 h-20 bg-white rounded-full shadow-md flex items-center justify-center">
    <img src="../images/logos/logo-name.png" alt="Logo描述" class="w-16 h-16 object-contain" onerror="this.style.display='none'; this.nextElementSibling.style.display='flex';">
    <div class="w-16 h-16 bg-color-100 rounded-full flex items-center justify-center text-color-600 font-bold text-lg" style="display: none;">备用文字</div>
</div>
```

## 注意事项

1. 确保logo图片具有适当的版权许可
2. 图片文件名要与HTML中的引用路径完全匹配
3. 建议使用SVG格式以获得更好的缩放效果
4. 定期检查和更新logo图片的时效性
