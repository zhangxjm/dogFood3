import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCart, addToCart, updateCartItem, removeCartItem, clearCart as apiClearCart } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])
  const totalItems = ref(0)
  const totalPrice = ref(0)

  const selectedItems = computed(() => {
    return cartItems.value.filter(item => item.selected)
  })

  const selectedTotalPrice = computed(() => {
    return selectedItems.value.reduce((sum, item) => sum + item.subtotal, 0)
  })

  const selectedCount = computed(() => {
    return selectedItems.value.length
  })

  async function fetchCart() {
    try {
      const result = await getCart()
      cartItems.value = result.items.map(item => ({ ...item, selected: true }))
      totalItems.value = result.total_items || 0
      totalPrice.value = result.total_price || 0
    } catch (error) {
      console.error('获取购物车失败:', error)
    }
  }

  async function addItem(productId, quantity = 1) {
    await addToCart({ product_id: productId, quantity })
    await fetchCart()
  }

  async function updateItem(itemId, quantity) {
    await updateCartItem({ item_id: itemId, quantity })
    await fetchCart()
  }

  async function removeItem(itemId) {
    await removeCartItem({ item_id: itemId })
    await fetchCart()
  }

  async function clearCart() {
    await apiClearCart()
    cartItems.value = []
    totalItems.value = 0
    totalPrice.value = 0
  }

  function toggleSelect(itemId) {
    const item = cartItems.value.find(i => i.id === itemId)
    if (item) {
      item.selected = !item.selected
    }
  }

  function toggleSelectAll(selected) {
    cartItems.value.forEach(item => {
      item.selected = selected
    })
  }

  function clearSelectedItems() {
    cartItems.value = cartItems.value.filter(item => !item.selected)
  }

  return {
    cartItems,
    totalItems,
    totalPrice,
    selectedItems,
    selectedTotalPrice,
    selectedCount,
    fetchCart,
    addItem,
    updateItem,
    removeItem,
    clearCart,
    toggleSelect,
    toggleSelectAll,
    clearSelectedItems
  }
})
