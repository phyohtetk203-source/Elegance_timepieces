let productGridContainer = document.querySelector(".featured__container");
let products = productGridContainer.querySelectorAll(".featured__card");

for (let i = 0; i < products.length; i++) {
    products[i].querySelector(".featured__button").addEventListener("click", function() {
        addtocart(this, "featured");  // Pass `this` correctly as the clicked button
    });
}

function addtocart(self, type) {
    let item = self.parentElement;  // Correctly reference the parent element

    // Ensure `item` is defined before accessing its properties
    if (!item) {
        console.error("Error: parent element is undefined.");
        return;
    }
    
    
    let name, price, imageFile;
    if (type == "featured") {
        name = item.querySelector(".featured__title").textContent;
        price = item.querySelector(".featured__price").textContent.split("$").pop();
        imageFile = item.querySelector(".featured__img").getAttribute('src');
    } else {
        name = item.querySelector(".products__title").textContent;
        price = item.querySelector(".products__price").textContent.split("$").pop();
        imageFile = item.querySelector(".products__img").getAttribute('src');
    }
    const image = imageFile.split('/').pop();
    let quantity = 1;
    // console.log(name, image, price);

    let proudctItem = {
        id: Date.now(),
        name,
        price,
        quantity,
        image
    };
    let storedItem = localStorage.getItem("jewelry-store");
    let itemArray = JSON.parse(storedItem);

    if (storedItem) {
        let alreadyExist = itemArray.find(item => item.name == name);
        if (alreadyExist) {
            alreadyExist.quantity++;
            localStorage.setItem("jewelry-store", JSON.stringify(itemArray));
            viewCart();
        } else {
            itemArray.push(proudctItem);
            localStorage.setItem("jewelry-store", JSON.stringify(itemArray));
            viewCart();
        }
    } else {
        localStorage.setItem("jewelry-store", JSON.stringify([proudctItem]));
        viewCart();
    }


}

let cart2 = document.querySelector("#cart-shop");
cart2.addEventListener("click", viewCart);

function viewCart() {
    let allPrice = document.querySelector(".cart-price-total");
    let totalSum = 0;
    let allProducts = JSON.parse(localStorage.getItem("jewelry-store"));

    let cartContainer = document.querySelector(".cart-items");
    let appendItem = "";
    if (allProducts) {
        allProducts.forEach(product => {
            totalSum += (parseInt(product.price) * parseInt(product.quantity));

            appendItem += `
                <div class="cart-item-product cart-item">
                <span class="product-id" style="display: none;">${product.id}</span>
                    <img src="img/${product.image}" width="80px" alt="">
                    <div class="cart-item-dedail">
                        <span class="cart-title">${product.name}</span>
                        <div class="selector">
                            <i class="fa-solid fa-minus min decrease-btn" onClick="decreaseQuantity(${product.id})"></i>
                            <input type="text" value="${product.quantity}" class="cart-item-value" disabled>
                            <i class="fa-solid fa-plus sum increase-btn" onClick="increaseQuantity(${product.id})"></i>
                        </div>
                        <span class="cart-item-price">$${product.price}</span>
                    </div>
                   <span class="btn productRemoveBtn" onClick="removeProduct(this,${product.id})">
                        <i class="fa-solid fa-trash"></i>
                   </span>
                </div> 
        `
        });

        cartContainer.innerHTML = appendItem;
        allPrice.textContent = "$" + totalSum;
    }
}



function removeProduct(pr, productId) {
    let product = pr.parentElement;
    product.remove();
    let allProducts = JSON.parse(localStorage.getItem("jewelry-store"));

    if (allProducts) {
        let updateArray = allProducts.filter(item => item.id !== productId);

        localStorage.setItem("jewelry-store", JSON.stringify(updateArray));
    }
    viewCart();
}

//increase decrease btn
function increaseQuantity(id) {
    let storedItem = localStorage.getItem("jewelry-store");
    let itemArray = JSON.parse(storedItem);

    let productItem = itemArray.find(item => item.id == id);
    productItem.quantity++;
    localStorage.setItem("jewelry-store", JSON.stringify(itemArray));
    viewCart();
}

function decreaseQuantity(id) {
    let storedItem = localStorage.getItem("jewelry-store");
    let itemArray = JSON.parse(storedItem);

    let productItem = itemArray.find(item => item.id == id);
    productItem.quantity > 1 ? productItem.quantity-- : "";
    localStorage.setItem("jewelry-store", JSON.stringify(itemArray));
    viewCart();
}


//all product

let main = document.querySelector(".main");
let allProductsBtn = main.querySelectorAll(".products__button");

for (let i = 0; i < allProductsBtn.length; i++) {
    allProductsBtn[i].addEventListener("click", function() {
        addtocart(this, "product");  // Correctly pass `this`
    });
}