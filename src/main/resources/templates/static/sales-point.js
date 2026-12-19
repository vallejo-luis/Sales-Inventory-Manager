function calculateTotal() {
    let total = 0;
    const quantities = document.querySelectorAll('.product-quantity');
    quantities.forEach((quantityInput, index) => {
        const price = parseFloat(document.querySelector(`#price-${index}`).textContent);
        const quantity = parseInt(quantityInput.value) || 0;
        const subtotal = price * quantity;
        document.getElementById(`subtotal-${index}`).textContent = subtotal.toFixed(2);
        total += subtotal;
    });
    document.getElementById('total').textContent = total.toFixed(2);
}
