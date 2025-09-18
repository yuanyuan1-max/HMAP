<template>
  <div class="wps-editor-container">
    <div class="editor-header">
      <div class="header-left">
        <h3>{{ title || '在线编辑' }}</h3>
        <span class="status-indicator" :class="{ 'saved': isSaved, 'saving': isSaving, 'unsaved': !isSaved && !isSaving }">
          {{ getStatusText() }}
        </span>
      </div>
      <div class="header-right">
        <el-button-group>
          <el-button size="small" @click="togglePreview" :type="showPreview ? 'primary' : 'default'">
            <el-icon><View /></el-icon>
            {{ showPreview ? '编辑模式' : '预览模式' }}
          </el-button>
          <el-button size="small" @click="saveDocument" :loading="isSaving" :disabled="isSaved">
            <el-icon><Check /></el-icon>
            保存
          </el-button>
          <el-button size="small" @click="downloadDocument">
            <el-icon><Download /></el-icon>
            下载
          </el-button>
        </el-button-group>
      </div>
    </div>
    
    <div class="editor-body">
      <!-- WPS编辑器容器 -->
      <div 
        ref="editorContainer" 
        class="wps-editor"
        :style="{ display: showPreview ? 'none' : 'block' }"
      ></div>
      
      <!-- 预览容器 -->
      <div 
        v-if="showPreview" 
        class="preview-container"
      >
        <!-- 调试信息 -->
        <!-- <div style="background: #f0f0f0; padding: 10px; margin-bottom: 10px; border: 1px solid #ccc;>
          <p><strong>调试信息：</strong></p>
          <p>showPreview: {{ showPreview }}</p>
          <p>previewContent: {{ previewContent }}</p>
          <p>wpsEditor存在: {{ !!wpsEditor }}</p>
        </div> -->
        <!-- 预览内容 -->
        <div v-html="previewContent"></div>
      </div>
    </div>
    
    <!-- 加载遮罩 -->
    <div v-if="isLoading" class="loading-overlay">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>正在加载编辑器...</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { View, Check, Download, Loading } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  title: {
    type: String,
    default: '在线编辑'
  },
  readonly: {
    type: Boolean,
    default: false
  },
  height: {
    type: String,
    default: '600px'
  }
})

// Emits
const emit = defineEmits(['update:modelValue', 'save', 'change'])

// 响应式数据
const editorContainer = ref(null)
const isLoading = ref(false)
const isSaving = ref(false)
const isSaved = ref(true)
const showPreview = ref(false)
const previewContent = ref('')

// WPS编辑器实例
let wpsEditor = null
let autoSaveTimer = null
let contentChangeTimer = null

// 初始化WPS编辑器
const initWPSEditor = async () => {
  try {
    isLoading.value = true
    
    // 检查是否已加载WPS脚本
    if (!window.WPS) {
      await loadWPSScript()
    }
    
    // 等待DOM更新
    await nextTick()
    
    if (!editorContainer.value) {
      throw new Error('编辑器容器未找到')
    }
    
    // 如果WPS不可用，使用备用编辑器
    if (!window.WPS || !window.WPS.WpsEditor) {
      console.warn('WPS编辑器不可用，使用备用编辑器')
      initFallbackEditor()
      return
    }
    
    // 创建WPS编辑器实例
    wpsEditor = new window.WPS.WpsEditor({
      container: editorContainer.value,
      width: '100%',
      height: props.height,
      readonly: props.readonly,
      onReady: () => {
        console.log('WPS编辑器初始化完成')
        isLoading.value = false
        
        // 设置初始内容
        if (props.modelValue) {
          wpsEditor.setContent(props.modelValue)
        }
        
        // 监听内容变化
        wpsEditor.on('contentChange', handleContentChange)
        
        // 启动自动保存
        startAutoSave()
      },
      onError: (error) => {
        console.error('WPS编辑器错误:', error)
        ElMessage.error('编辑器初始化失败: ' + error.message)
        isLoading.value = false
      }
    })
    
  } catch (error) {
    console.log('WPS编辑器不可用，使用备用编辑器')
    initFallbackEditor()
  }
}

// 初始化备用编辑器
const initFallbackEditor = () => {
  try {
    if (!editorContainer.value) {
      throw new Error('编辑器容器未找到')
    }
    
    // 创建简单的富文本编辑器
    const contenteditableValue = props.readonly ? 'false' : 'true'
    // 构建工具栏HTML
    const toolbarHtml = props.readonly ? '' : `
      <div class="editor-toolbar" style="
        padding: 8px 12px;
        border-bottom: 1px solid #e4e7ed;
        background: #f8f9fa;
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
      ">
        <button type="button" onclick="document.execCommand('bold')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          font-weight: bold;
        " title="粗体">B</button>
        <button type="button" onclick="document.execCommand('italic')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          font-style: italic;
        " title="斜体">I</button>
        <button type="button" onclick="document.execCommand('underline')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          text-decoration: underline;
        " title="下划线">U</button>
        <button type="button" onclick="document.execCommand('insertUnorderedList')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
        " title="无序列表">• 列表</button>
        <button type="button" onclick="document.execCommand('insertOrderedList')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
        " title="有序列表">1. 列表</button>
        <select onchange="changeFontSize(this.value)" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          margin-left: 5px;
        " title="字号">
          <option value="">字号</option>
          <option value="12px">12px</option>
          <option value="14px">14px</option>
          <option value="16px">16px</option>
          <option value="18px">18px</option>
          <option value="20px">20px</option>
          <option value="24px">24px</option>
          <option value="28px">28px</option>
          <option value="32px">32px</option>
        </select>
        <button type="button" onclick="changeFontSize('larger')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          margin-left: 2px;
        " title="增大字号">A+</button>
        <button type="button" onclick="changeFontSize('smaller')" style="
          padding: 4px 8px;
          border: 1px solid #dcdfe6;
          background: #fff;
          border-radius: 4px;
          cursor: pointer;
          margin-left: 2px;
        " title="减小字号">A-</button>
      </div>
    `
    
    editorContainer.value.innerHTML = `
      <div class="fallback-editor-container" style="
        width: 100%;
        height: ${props.height};
        border: 1px solid #dcdfe6;
        border-radius: 4px;
        background: #fff;
        display: flex;
        flex-direction: column;
        ${props.readonly ? 'background: #f5f7fa;' : ''}
      ">
        ${toolbarHtml}
        <div class="fallback-editor" style="
          flex: 1;
          padding: 12px;
          font-size: 14px;
          line-height: 1.5;
          outline: none;
          overflow-y: auto;
          ${props.readonly ? 'cursor: not-allowed;' : ''}
        " contenteditable="${contenteditableValue}" placeholder="请输入内容...">
          ${props.modelValue || ''}
        </div>
      </div>
    `
    
    const editor = editorContainer.value.querySelector('.fallback-editor')
    
    // 添加字号调整功能
    window.changeFontSize = (size) => {
      const selection = window.getSelection()
      
      // 如果没有选中文本，提示用户先选中文字
      if (selection.rangeCount === 0 || selection.toString().trim() === '') {
        ElMessage.warning('请先选中要调整字号的文字')
        return
      }
      
      const range = selection.getRangeAt(0)
      
      // 检查选中的内容是否有效
      if (range.collapsed) {
        ElMessage.warning('请先选中要调整字号的文字')
        return
      }
      
      if (size === 'larger') {
        // 获取当前字号并增大
        const currentElement = range.commonAncestorContainer.nodeType === 3 
          ? range.commonAncestorContainer.parentElement 
          : range.commonAncestorContainer
        const currentSize = getCurrentFontSize(currentElement)
        const newSize = Math.min(48, currentSize + 2) // 最大48px，每次增加2px
        console.log('增大字号:', currentSize, '->', newSize)
        setFontSize(range, newSize + 'px')
      } else if (size === 'smaller') {
        // 获取当前字号并减小
        const currentElement = range.commonAncestorContainer.nodeType === 3 
          ? range.commonAncestorContainer.parentElement 
          : range.commonAncestorContainer
        const currentSize = getCurrentFontSize(currentElement)
        const newSize = Math.max(8, currentSize - 2) // 最小8px，每次减少2px
        console.log('减小字号:', currentSize, '->', newSize)
        setFontSize(range, newSize + 'px')
      } else if (size) {
        // 直接设置字号
        console.log('直接设置字号:', size)
        setFontSize(range, size)
      }
      
      // 不在这里重新设置选中状态，让setFontSize内部处理
    }
    
    // 获取当前字号
    const getCurrentFontSize = (element) => {
      // 确保element是有效的Element对象
      if (!element || !element.nodeType || element.nodeType !== 1) {
        return 14 // 默认字号
      }
      
      let currentElement = element
      while (currentElement && currentElement !== editor) {
        try {
          // 首先检查内联样式
          if (currentElement.style && currentElement.style.fontSize) {
            const size = parseInt(currentElement.style.fontSize)
            if (!isNaN(size) && size > 0) {
              console.log('从内联样式获取字号:', size)
              return size
            }
          }
          
          // 然后检查计算样式
          const fontSize = window.getComputedStyle(currentElement).fontSize
          if (fontSize && fontSize !== 'inherit' && fontSize !== 'initial') {
            const size = parseInt(fontSize)
            if (!isNaN(size) && size > 0) {
              console.log('从计算样式获取字号:', size)
              return size
            }
          }
        } catch (error) {
          console.warn('获取字体大小失败:', error)
        }
        currentElement = currentElement.parentElement
      }
      console.log('使用默认字号: 14px')
      return 14 // 默认字号
    }
    
    // 设置字号
    const setFontSize = (range, fontSize) => {
      try {
        console.log('设置字号:', fontSize, '选中内容:', range.toString())
        
        // 检查选中的内容是否在同一个文本节点中
        if (range.startContainer === range.endContainer && range.startContainer.nodeType === 3) {
          // 选中内容在同一个文本节点中
          const textNode = range.startContainer
          const selectedText = textNode.textContent.substring(range.startOffset, range.endOffset)
          
          console.log('选中文本:', selectedText)
          
          // 创建span包装选中的文本
          const span = document.createElement('span')
          span.style.fontSize = fontSize
          span.style.fontWeight = 'normal' // 确保不是加粗
          span.textContent = selectedText
          
          // 替换选中的文本
          range.deleteContents()
          range.insertNode(span)
          
          // 重新选中新创建的span，确保可以继续调整
          setTimeout(() => {
            const newRange = document.createRange()
            newRange.selectNodeContents(span)
            const selection = window.getSelection()
            selection.removeAllRanges()
            selection.addRange(newRange)
            console.log('重新选中完成，可以继续调整')
          }, 10)
          
        } else {
          // 选中内容跨越多个节点，使用surroundContents
          const span = document.createElement('span')
          span.style.fontSize = fontSize
          span.style.fontWeight = 'normal' // 确保不是加粗
          
          try {
            range.surroundContents(span)
            
            // 重新选中包装后的内容
            setTimeout(() => {
              const newRange = document.createRange()
              newRange.selectNodeContents(span)
              const selection = window.getSelection()
              selection.removeAllRanges()
              selection.addRange(newRange)
              console.log('重新选中完成，可以继续调整')
            }, 10)
            
          } catch (e) {
            // 如果无法包围内容，则提取内容并重新包装
            const contents = range.extractContents()
            span.appendChild(contents)
            range.insertNode(span)
            
            // 重新选中包装后的内容
            setTimeout(() => {
              const newRange = document.createRange()
              newRange.selectNodeContents(span)
              const selection = window.getSelection()
              selection.removeAllRanges()
              selection.addRange(newRange)
              console.log('重新选中完成，可以继续调整')
            }, 10)
          }
        }
        
        console.log('字号设置完成，当前内容:', editor.innerHTML)
        
        // 触发内容变化事件，确保保存
        handleContentChange(editor.innerHTML)
        
      } catch (error) {
        console.error('设置字号失败:', error)
        ElMessage.error('设置字号失败')
      }
    }
    
    // 为现有图片添加大小调整功能
    const addImageResizeHandlers = (img) => {
      console.log('addImageResizeHandlers 被调用，图片:', img)
      
      // 检查图片是否有效
      if (!img || !img.tagName || img.tagName !== 'IMG') {
        console.warn('无效的图片元素')
        return
      }
      
      // 检查图片是否已经处理过
      if (img.dataset.resizeHandlersAdded) {
        console.log('图片已经添加过调整功能，跳过')
        return
      }
      
      img.style.maxWidth = '100%'
      img.style.height = 'auto'
      img.style.cursor = 'pointer'
      img.style.border = '2px solid transparent'
      img.style.position = 'static'
      img.style.display = 'inline-block'
      img.title = '点击选中，拖拽调整大小'
      
      // 确保图片的父容器有正确的定位
      if (img.parentNode && img.parentNode.style.position !== 'relative') {
        img.parentNode.style.position = 'relative'
        img.parentNode.style.display = 'inline-block'
      }
      
      // 创建调整手柄
      const createResizeHandles = () => {
        const handles = document.createElement('div')
        handles.style.position = 'absolute'
        handles.style.top = '0'
        handles.style.left = '0'
        handles.style.width = '100%'
        handles.style.height = '100%'
        handles.style.pointerEvents = 'none'
        handles.style.border = '2px solid #409EFF'
        handles.style.display = 'none'
        handles.style.boxSizing = 'border-box'
        handles.className = 'resize-handles'
        
        // 创建8个调整手柄（像Word那样）
        const handlePositions = [
          { pos: 'top-left', cursor: 'nw-resize', style: { top: '-5px', left: '-5px' } },
          { pos: 'top-center', cursor: 'n-resize', style: { top: '-5px', left: '50%', transform: 'translateX(-50%)' } },
          { pos: 'top-right', cursor: 'ne-resize', style: { top: '-5px', right: '-5px' } },
          { pos: 'middle-left', cursor: 'w-resize', style: { top: '50%', left: '-5px', transform: 'translateY(-50%)' } },
          { pos: 'middle-right', cursor: 'e-resize', style: { top: '50%', right: '-5px', transform: 'translateY(-50%)' } },
          { pos: 'bottom-left', cursor: 'sw-resize', style: { bottom: '-5px', left: '-5px' } },
          { pos: 'bottom-center', cursor: 's-resize', style: { bottom: '-5px', left: '50%', transform: 'translateX(-50%)' } },
          { pos: 'bottom-right', cursor: 'se-resize', style: { bottom: '-5px', right: '-5px' } }
        ]
        
        const resizeHandles = {}
        
        handlePositions.forEach(({ pos, cursor, style }) => {
          const handle = document.createElement('div')
          handle.style.position = 'absolute'
          handle.style.width = '10px'
          handle.style.height = '10px'
          handle.style.backgroundColor = '#409EFF'
          handle.style.border = '1px solid #fff'
          handle.style.cursor = cursor
          handle.style.pointerEvents = 'all'
          handle.style.borderRadius = '50%'
          handle.style.zIndex = '1000'
          handle.style.userSelect = 'none'
          
          // 强制设置光标样式
          handle.setAttribute('style', handle.getAttribute('style') + `; cursor: ${cursor} !important;`)
          
          // 应用位置样式
          Object.assign(handle.style, style)
          
          handle.className = `resize-handle-${pos}`
          handle.title = `调整${pos} (${cursor})`
          
          // 添加悬停效果和调试
          handle.addEventListener('mouseenter', (e) => {
            console.log(`鼠标悬停在${pos}手柄上，光标应该是${cursor}`)
            handle.style.backgroundColor = '#67C23A'
            handle.style.transform = 'scale(1.2)'
            // 直接设置光标
            e.target.style.cursor = cursor
            document.body.style.cursor = cursor
            console.log(`实际设置的光标: ${e.target.style.cursor}`)
          })
          
          handle.addEventListener('mouseleave', (e) => {
            handle.style.backgroundColor = '#409EFF'
            handle.style.transform = 'scale(1)'
            document.body.style.cursor = 'default'
            console.log(`离开${pos}手柄`)
          })
          
          // 添加点击调试
          handle.addEventListener('click', (e) => {
            e.preventDefault()
            e.stopPropagation()
            console.log(`点击了${pos}手柄，开始调整`)
          })
          
          handles.appendChild(handle)
          resizeHandles[pos] = handle
        })
        
        // 将手柄插入到图片的父容器中，但确保只覆盖图片
        if (img.parentNode) {
          img.parentNode.insertBefore(handles, img.nextSibling)
        } else {
          console.error('图片没有父节点，无法插入调整手柄')
          return { handles: null, resizeHandles: {} }
        }
        
        // 确保手柄只覆盖图片区域
        const imgRect = img.getBoundingClientRect()
        const parentRect = img.parentNode.getBoundingClientRect()
        
        handles.style.left = (imgRect.left - parentRect.left) + 'px'
        handles.style.top = (imgRect.top - parentRect.top) + 'px'
        handles.style.width = imgRect.width + 'px'
        handles.style.height = imgRect.height + 'px'
        
        console.log('手柄创建完成，数量:', handles.children.length)
        console.log('手柄容器位置:', handles.style.position)
        console.log('手柄容器大小:', handles.style.width, handles.style.height)
        
        return { handles, resizeHandles }
      }
      
      const { handles, resizeHandles } = createResizeHandles()
      
      // 如果手柄创建失败，直接返回
      if (!handles) {
        console.error('无法为图片创建调整手柄')
        return
      }
      
      // 点击选中图片
      img.addEventListener('click', (e) => {
        e.preventDefault()
        e.stopPropagation()
        
        console.log('图片被点击了！')
        
        // 取消其他图片的选中状态
        const allImages = editor.querySelectorAll('img')
        allImages.forEach(otherImg => {
          if (otherImg !== img) {
            otherImg.style.border = '2px solid transparent'
            const otherHandles = otherImg.parentNode?.querySelector('.resize-handles')
            if (otherHandles) otherHandles.style.display = 'none'
          }
        })
        
        // 选中当前图片
        img.style.border = '2px solid #409EFF'
        handles.style.display = 'block'
        
        // 更新手柄位置以匹配图片
        updateHandlesPosition()
        
        // 移除测试按钮，避免挡视线
        // const testButton = document.createElement('button')
        // testButton.textContent = '测试手柄'
        // testButton.style.position = 'absolute'
        // testButton.style.top = '-30px'
        // testButton.style.left = '0'
        // testButton.style.zIndex = '9999'
        // testButton.style.backgroundColor = 'red'
        // testButton.style.color = 'white'
        // testButton.style.border = 'none'
        // testButton.style.padding = '5px'
        // testButton.onclick = () => {
        //   console.log('测试按钮被点击！')
        //   console.log('手柄是否可见:', handles.style.display)
        //   console.log('手柄子元素:', Array.from(handles.children))
        // }
        // img.parentNode.insertBefore(testButton, handles)
      })
      
      // 拖拽调整大小
      let isResizing = false
      let startX, startY, startWidth, startHeight
      let resizeDirection = ''
      
      // 为每个手柄添加拖拽事件
      Object.keys(resizeHandles).forEach(direction => {
        const handle = resizeHandles[direction]
        
        handle.addEventListener('mousedown', (e) => {
          e.preventDefault()
          e.stopPropagation()
          isResizing = true
          resizeDirection = direction
          startX = e.clientX
          startY = e.clientY
          startWidth = img.offsetWidth
          startHeight = img.offsetHeight
          
          // 设置对应的光标
          const cursor = handle.style.cursor
          document.body.style.cursor = cursor
        })
      })
      
      const handleMouseMove = (e) => {
        if (isResizing) {
          const deltaX = e.clientX - startX
          const deltaY = e.clientY - startY
          
          let newWidth = startWidth
          let newHeight = startHeight
          
          // 简化的调整逻辑，只调整大小，不改变位置
          switch (resizeDirection) {
            case 'top-left':
            case 'top-right':
            case 'bottom-left':
            case 'bottom-right':
              // 角点调整：同时调整宽度和高度
              newWidth = Math.max(50, startWidth + (resizeDirection.includes('right') ? deltaX : -deltaX))
              newHeight = Math.max(50, startHeight + (resizeDirection.includes('bottom') ? deltaY : -deltaY))
              break
            case 'top-center':
            case 'bottom-center':
              // 上下调整：只调整高度
              newHeight = Math.max(50, startHeight + (resizeDirection === 'bottom-center' ? deltaY : -deltaY))
              break
            case 'middle-left':
            case 'middle-right':
              // 左右调整：只调整宽度
              newWidth = Math.max(50, startWidth + (resizeDirection === 'middle-right' ? deltaX : -deltaX))
              break
          }
          
          // 只调整图片大小
          img.style.width = newWidth + 'px'
          img.style.height = newHeight + 'px'
          
          // 立即更新手柄位置和大小
          updateHandlesPosition()
        }
      }
      
      const updateHandlesPosition = () => {
        if (!handles || !img.parentNode) return
        
        const imgRect = img.getBoundingClientRect()
        const parentRect = img.parentNode.getBoundingClientRect()
        
        handles.style.left = (imgRect.left - parentRect.left) + 'px'
        handles.style.top = (imgRect.top - parentRect.top) + 'px'
        handles.style.width = imgRect.width + 'px'
        handles.style.height = imgRect.height + 'px'
      }
      
      const handleMouseUp = () => {
        if (isResizing) {
          isResizing = false
          resizeDirection = ''
          document.body.style.cursor = 'default'
          // 最终更新一次手柄位置
          updateHandlesPosition()
        }
      }
      
      document.addEventListener('mousemove', handleMouseMove)
      document.addEventListener('mouseup', handleMouseUp)
      
      // 点击其他地方取消选中
      document.addEventListener('click', (e) => {
        if (!img.contains(e.target) && handles && !handles.contains(e.target)) {
          img.style.border = '2px solid transparent'
          handles.style.display = 'none'
        }
      })
      
      // 标记图片已处理
      img.dataset.resizeHandlersAdded = 'true'
      console.log('图片调整功能添加完成')
    }
    
    // 为所有现有图片添加调整功能
    const images = editor.querySelectorAll('img')
    console.log('找到图片数量:', images.length)
    images.forEach((img, index) => {
      console.log(`处理图片 ${index}:`, img)
      addImageResizeHandlers(img)
    })
    
    // 监听新插入的图片
    const observer = new MutationObserver((mutations) => {
      console.log('MutationObserver 检测到变化:', mutations.length)
      mutations.forEach((mutation) => {
        mutation.addedNodes.forEach((node) => {
          console.log('新增节点:', node.tagName, node)
          if (node.tagName === 'IMG') {
            console.log('检测到新图片，延迟添加调整功能')
            // 延迟执行，确保图片完全插入到DOM中
            setTimeout(() => {
              if (node.parentNode) {
                addImageResizeHandlers(node)
              } else {
                console.warn('图片还没有父节点，跳过调整功能')
              }
            }, 100)
          }
        })
      })
    })
    
    observer.observe(editor, { childList: true, subtree: true })
    
    
    // 创建模拟的WPS编辑器对象
    wpsEditor = {
      setContent: (content) => {
        if (editor) {
          editor.innerHTML = content || ''
        }
      },
      getContent: () => {
        return editor ? editor.innerHTML : ''
      },
      on: (event, callback) => {
        if (event === 'contentChange' && editor) {
          const handleInput = (event) => {
            const content = editor.innerHTML
            callback(content)
          }
          editor.addEventListener('input', handleInput)
          editor.addEventListener('paste', handleInput)
        }
      },
      destroy: () => {
        if (editor) {
          // 移除所有事件监听器
          const newEditor = editor.cloneNode(true)
          editor.parentNode.replaceChild(newEditor, editor)
        }
      }
    }
    
    // 处理图片粘贴
    const handlePaste = (event) => {
      const items = event.clipboardData?.items
      if (items) {
        for (let i = 0; i < items.length; i++) {
          const item = items[i]
          if (item.type.indexOf('image') !== -1) {
            event.preventDefault()
            const file = item.getAsFile()
            if (file) {
              const reader = new FileReader()
              reader.onload = (e) => {
                const img = document.createElement('img')
                img.src = e.target.result
                img.style.maxWidth = '100%'
                img.style.height = 'auto'
                img.style.margin = '10px 0'
                img.style.cursor = 'pointer'
                img.style.border = '2px solid transparent'
                
                console.log('图片粘贴，Base64长度:', e.target.result.length)
                
                // 插入图片到编辑器
                const selection = window.getSelection()
                if (selection.rangeCount > 0) {
                  const range = selection.getRangeAt(0)
                  range.deleteContents()
                  range.insertNode(img)
                  range.setStartAfter(img)
                  range.collapse(true)
                  selection.removeAllRanges()
                  selection.addRange(range)
                } else {
                  editor.appendChild(img)
                }
                
                // 添加图片调整功能
                setTimeout(() => {
                  console.log('准备添加图片调整功能，图片:', img)
                  addImageResizeHandlers(img)
                  console.log('图片调整功能添加完成')
                }, 100)
                
                // 触发内容变化
                console.log('图片粘贴完成，内容长度:', editor.innerHTML.length)
                handleContentChange(editor.innerHTML)
              }
              reader.readAsDataURL(file)
            }
            break
          }
        }
      }
    }
    
    // 监听内容变化
    if (editor) {
      const handleInput = (event) => {
        const content = editor.innerHTML
        handleContentChange(content)
      }
      editor.addEventListener('input', handleInput)
      editor.addEventListener('paste', handlePaste)
    }
    
    // 启动自动保存
    startAutoSave()
    
    isLoading.value = false
    console.log('备用编辑器初始化完成')
    
  } catch (error) {
    console.error('初始化备用编辑器失败:', error)
    ElMessage.error('编辑器初始化失败')
    isLoading.value = false
  }
}

// 加载WPS脚本
const loadWPSScript = () => {
  return new Promise((resolve, reject) => {
    // 检查是否已经加载
    if (window.WPS) {
      resolve()
      return
    }
    
    // 由于WPS脚本不可用，直接使用备用编辑器
    console.log('WPS脚本不可用，使用备用编辑器')
    reject(new Error('WPS脚本不可用'))
  })
}

// 处理内容变化
const handleContentChange = (content) => {
  isSaved.value = false
  
  // 防抖处理，避免频繁触发
  if (contentChangeTimer) {
    clearTimeout(contentChangeTimer)
  }
  
  contentChangeTimer = setTimeout(() => {
    console.log('WPSEditor emit content, 长度:', content.length, '包含图片:', content.includes('<img'))
    emit('update:modelValue', content)
    emit('change', content)
  }, 300) // 300ms防抖
}

// 保存文档
const saveDocument = async () => {
  if (!wpsEditor) return
  
  try {
    isSaving.value = true
    
    // 获取文档内容
    const content = wpsEditor.getContent()
    
    // 触发保存事件
    emit('save', content)
    
    isSaved.value = true
    ElMessage.success('文档保存成功')
    
  } catch (error) {
    console.error('保存文档失败:', error)
    ElMessage.error('保存失败')
  } finally {
    isSaving.value = false
  }
}

// 下载文档
const downloadDocument = () => {
  if (!wpsEditor) return
  
  try {
    // 获取文档内容并下载
    const content = wpsEditor.getContent()
    const blob = new Blob([content], { type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${props.title || 'document'}.docx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('文档下载成功')
  } catch (error) {
    console.error('下载文档失败:', error)
    ElMessage.error('下载失败')
  }
}

// 切换预览模式
const togglePreview = () => {
  console.log('切换预览模式，当前状态:', showPreview.value)
  showPreview.value = !showPreview.value
  console.log('切换后状态:', showPreview.value)
  
  if (showPreview.value) {
    // 生成预览内容
    console.log('开始生成预览内容')
    generatePreview()
  }
}

// 生成预览内容
const generatePreview = () => {
  console.log('=== 开始生成预览内容 ===')
  console.log('wpsEditor存在:', !!wpsEditor)
  
  if (!wpsEditor) {
    console.log('WPS编辑器未初始化')
    previewContent.value = '<div style="padding: 20px; background: #fff3cd; border: 1px solid #ffeaa7; border-radius: 4px;"><h3>编辑器未初始化</h3><p>请等待编辑器加载完成后再预览</p></div>'
    return
  }
  
  try {
    // 获取HTML格式的内容用于预览
    const htmlContent = wpsEditor.getContent()
    console.log('获取到的内容:', htmlContent)
    console.log('内容长度:', htmlContent ? htmlContent.length : 0)
    
    if (htmlContent && htmlContent.trim()) {
      // 清理预览内容，移除调整手柄等编辑元素，但保留样式
      const cleanContent = htmlContent
        .replace(/<div class="resize-handles"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄
        .replace(/<div[^>]*class="[^"]*resize-handle[^"]*"[^>]*>.*?<\/div>/gs, '') // 移除调整手柄元素
        .replace(/class="[^"]*"/g, '') // 移除class属性
        .replace(/title="[^"]*"/g, '') // 移除title属性
        .replace(/data-[^=]*="[^"]*"/g, '') // 移除data属性
        .replace(/\s+/g, ' ') // 压缩空白
        .trim()
      
      previewContent.value = cleanContent
    } else {
      previewContent.value = '<div style="padding: 20px; background: #d1ecf1; border: 1px solid #bee5eb; border-radius: 4px;"><h3>暂无内容</h3><p>请在编辑器中输入一些内容后再预览</p></div>'
    }
    
    console.log('预览内容已设置:', previewContent.value)
    console.log('=== 预览内容生成完成 ===')
  } catch (error) {
    console.error('生成预览失败:', error)
    previewContent.value = '<div style="padding: 20px; background: #f8d7da; border: 1px solid #f5c6cb; border-radius: 4px;"><h3>预览生成失败</h3><p>错误: ' + error.message + '</p></div>'
  }
}

// 启动自动保存
const startAutoSave = () => {
  autoSaveTimer = setInterval(() => {
    if (!isSaved.value && !isSaving.value) {
      saveDocument()
    }
  }, 30000) // 30秒自动保存
}

// 停止自动保存
const stopAutoSave = () => {
  if (autoSaveTimer) {
    clearInterval(autoSaveTimer)
    autoSaveTimer = null
  }
}

// 获取状态文本
const getStatusText = () => {
  if (isSaving.value) return '保存中...'
  if (isSaved.value) return '已保存'
  return '未保存'
}

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  if (wpsEditor && newValue !== wpsEditor.getContent()) {
    wpsEditor.setContent(newValue)
    isSaved.value = true
  }
})

// 组件挂载
onMounted(() => {
  initWPSEditor()
})

// 组件卸载
onUnmounted(() => {
  stopAutoSave()
  if (wpsEditor) {
    wpsEditor.destroy()
  }
})
</script>

<style lang="scss" scoped>
.wps-editor-container {
  position: relative;
  width: 100%;
  height: 100%;
  border: 1px solid var(--border-color);
  border-radius: 8px;
  background: #fff;
  overflow: hidden;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--background-lighter);
  border-bottom: 1px solid var(--border-lighter);
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    
    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: var(--text-primary);
    }
    
    .status-indicator {
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 12px;
      font-weight: 500;
      
      &.saved {
        background: #f0f9ff;
        color: #0369a1;
        border: 1px solid #bae6fd;
      }
      
      &.saving {
        background: #fef3c7;
        color: #d97706;
        border: 1px solid #fde68a;
      }
      
      &.unsaved {
        background: #fef2f2;
        color: #dc2626;
        border: 1px solid #fecaca;
      }
    }
  }
  
  .header-right {
    .el-button-group {
      .el-button {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

.editor-body {
  position: relative;
  height: calc(100% - 60px);
  
  .wps-editor {
    width: 100%;
    height: 100%;
  }
  
  .preview-container {
    width: 100%;
    height: 100%;
    padding: 20px;
    overflow-y: auto;
    background: #fff;
    
    :deep(h1), :deep(h2), :deep(h3), :deep(h4), :deep(h5), :deep(h6) {
      margin-top: 0;
      margin-bottom: 16px;
      font-weight: 600;
      line-height: 1.25;
    }
    
    :deep(p) {
      margin-bottom: 16px;
      line-height: 1.6;
    }
    
    :deep(ul), :deep(ol) {
      margin-bottom: 16px;
      padding-left: 24px;
    }
    
    :deep(li) {
      margin-bottom: 4px;
    }
    
    :deep(table) {
      width: 100%;
      border-collapse: collapse;
      margin-bottom: 16px;
    }
    
    :deep(th), :deep(td) {
      border: 1px solid #e5e7eb;
      padding: 8px 12px;
      text-align: left;
    }
    
    :deep(th) {
      background: #f9fafb;
      font-weight: 600;
    }
  }
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  z-index: 1000;
  
  .el-icon {
    font-size: 24px;
    color: var(--primary-color);
  }
  
  span {
    font-size: 14px;
    color: var(--text-secondary);
  }
}

/* 图片调整手柄样式 */
.resize-handles {
  pointer-events: none;
  
  * {
    pointer-events: all;
  }
}

/* 调整手柄光标样式 - 使用:deep()穿透scoped */
:deep(.resize-handle-top-left) {
  cursor: nw-resize !important;
}

:deep(.resize-handle-top-center) {
  cursor: n-resize !important;
}

:deep(.resize-handle-top-right) {
  cursor: ne-resize !important;
}

:deep(.resize-handle-middle-left) {
  cursor: w-resize !important;
}

:deep(.resize-handle-middle-right) {
  cursor: e-resize !important;
}

:deep(.resize-handle-bottom-left) {
  cursor: sw-resize !important;
}

:deep(.resize-handle-bottom-center) {
  cursor: s-resize !important;
}

:deep(.resize-handle-bottom-right) {
  cursor: se-resize !important;
}

// 响应式设计
@media (max-width: 768px) {
  .editor-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
    
    .header-left {
      justify-content: center;
    }
    
    .header-right {
      .el-button-group {
        width: 100%;
        display: flex;
        
        .el-button {
          flex: 1;
          justify-content: center;
        }
      }
    }
  }
}
</style>
