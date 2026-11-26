package com.example.surmarket

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.Locale

class FragmentCart : Fragment(R.layout.fragment_cart) {

    private var restoreActionBar = false

    private val products = listOf(
        CartProduct("Té Verde Mate", 499, R.drawable.te_verde_mate),
        CartProduct("Fideo", 250, R.drawable.fideo),
        CartProduct("Dulce de Leche", 375, R.drawable.dulce_de_leche)
    )

    override fun onStart() {
        super.onStart()
        val actionBar = (activity as? AppCompatActivity)?.supportActionBar
        restoreActionBar = actionBar?.isShowing == true
        actionBar?.hide()
    }

    override fun onStop() {
        if (restoreActionBar) {
            (activity as? AppCompatActivity)?.supportActionBar?.show()
            restoreActionBar = false
        }
        super.onStop()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val subtotalText = view.findViewById<TextView>(R.id.TXV_FRGCart_Subtotal)
        val shippingText = view.findViewById<TextView>(R.id.TXV_FRGCart_Shipping)
        val totalText = view.findViewById<TextView>(R.id.TXV_FRGCart_Total)

        fun updateSummary() {
            val subtotal = products.sumOf { it.subtotal }
            subtotalText.text = money(subtotal)
            shippingText.text = money(0)
            totalText.text = money(subtotal)
        }

        val cartAdapter = CartAdapter(products, ::updateSummary)

        view.findViewById<RecyclerView>(R.id.RVW_FRGCart_Items).apply {
            layoutManager = LinearLayoutManager(context)
            adapter = cartAdapter
        }

        view.findViewById<View>(R.id.BTN_FRGCart_Back).setOnClickListener {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottom_navigation)
                .selectedItemId = R.id.productsListFragment
        }

        view.findViewById<View>(R.id.BTN_FRGCart_Clear).setOnClickListener {
            products.forEachIndexed { index, product ->
                if (product.quantity > 0) {
                    product.quantity = 0
                    cartAdapter.notifyItemChanged(index)
                }
            }
            updateSummary()
        }

        view.findViewById<View>(R.id.BTN_FRGCart_Checkout).setOnClickListener { button ->
            val message = if (products.any { it.quantity > 0 }) {
                "GRACIAS POR SU COMPRA"
            } else {
                "El carrito está vacío"
            }

            Toast.makeText(button.context, message, Toast.LENGTH_SHORT).show()
        }

        updateSummary()
    }
}

private data class CartProduct(
    val name: String,
    val unitPrice: Int,
    val imageResId: Int,
    var quantity: Int = 0
) {
    val subtotal: Int
        get() = unitPrice * quantity
}

private class CartAdapter(
    private val products: List<CartProduct>,
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    inner class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val image = view.findViewById<ImageView>(R.id.IMV_ItemCart_Product)
        private val name = view.findViewById<TextView>(R.id.TXV_ItemCart_Name)
        private val price = view.findViewById<TextView>(R.id.TXV_ItemCart_Price)
        private val subtotal = view.findViewById<TextView>(R.id.TXV_ItemCart_Subtotal)
        private val quantity = view.findViewById<TextView>(R.id.TXV_ItemCart_Quantity)
        private val plus = view.findViewById<View>(R.id.BTN_ItemCart_Plus)
        private val minus = view.findViewById<View>(R.id.BTN_ItemCart_Minus)
        private val clear = view.findViewById<View>(R.id.BTN_ItemCart_Clear)

        fun bind(product: CartProduct) {
            image.setImageResource(product.imageResId)
            name.text = product.name
            price.text = "Precio: ${money(product.unitPrice)}"
            showQuantity(product)

            plus.setOnClickListener {
                changeQuantity(product, product.quantity + 1)
                Toast.makeText(it.context, "MAS", Toast.LENGTH_SHORT).show()
            }

            minus.setOnClickListener {
                changeQuantity(product, (product.quantity - 1).coerceAtLeast(0))
                Toast.makeText(it.context, "MENOS", Toast.LENGTH_SHORT).show()
            }

            clear.setOnClickListener {
                changeQuantity(product, 0)
            }
        }

        private fun changeQuantity(product: CartProduct, newQuantity: Int) {
            product.quantity = newQuantity
            showQuantity(product)
            onQuantityChanged()
        }

        private fun showQuantity(product: CartProduct) {
            quantity.text = product.quantity.toString()
            subtotal.text = money(product.subtotal)
        }
    }
}

private fun money(cents: Int): String =
    String.format(Locale.US, "%.2f Bs.", cents / 100.0)