<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:import url="header.html" charEncoding="UTF-8"/>

<main>
    <nav class = "breadcrumb" >
        <a href = "home.jsp">Trang Chủ</a>
        <span>/</span>
        <a href = "sneaker.jsp">Sneaker</a>
        <span>/</span>
        <a href = "current" >Count 01</a>
    </nav>

    <section>
        <img src = "https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3" alt = "Count 1 Trắng/Xam">

        <form action = "addTocart" method = "post">
            <input type = "hidden" name = action value = "addToCart">
            <p>Stryde essentials</p>
            <h1>Stryde Count 01</h1>
            <p>1.290.000 đ</p>
            <p> Một đôi giày mỗi ngày. Phong cách tối giản cùng chất liệu da mềm mang đến sự thoải mái<br>
                từ văn phòng đến những cuộc hẹn cuối tuần.
            </p>

            <h3>Màu sắc: Trắng/Xám</h3>
            <div class = "color-item" >
                <label>
                    <input type = "radio" name = "color" value = "addToCart" >
                    <span class="color black"></span>
                </label>

                <label>
                    <input type = "radio" name = "color" value = "white" >
                    <span class="color white"></span>
                </label>

                <label>
                    <input type = "radio" name = "color" value = "red" >
                    <span class="color red"></span>
                </label>
            </div>

            <h3>Chọn size: </h3>
            <button>Hướng dẫn chọn size</button>
            <div class = "size-item">
                <label>
                    <input type = "radio" name = "size" value = "36" >
                    <span>36</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "37" >
                    <span>37</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "38" >
                    <span>38</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "39" >
                    <span>39</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "40" >
                    <span>40</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "41" >
                    <span>41</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "42" >
                    <span>42</span>
                </label>

                <label>
                    <input type = "radio" name = "size" value = "43" >
                    <span>43</span>
                </label>
            </div>

            <p>Số Lượng: </p>
            <input type = "number" name = "quantity" value = 1 min = 1 max = 99>

            <input type = "submit" name = "addToCart" value = "Thêm vào giỏ hàng" >


            <h3>Miễn phí giao hàng cho đơn từ 1.000.000đ</h3>
            <p>đổi size trong 30 ngày - thanh toán an toàn</p>

        </form>
    </section>

    <section>
        <h1>Đơn giản,không đơn điệu</h1>
        <p>Count 1 được thiết kế để trở thành đôi giày bạn luôn muốn mang theo, Đường nét gọn ràng, tông màu <br>
            trung tính và đệm lót êm ái giúp mỗi bước chân đều nhẹ nhàng.
        </p>

        <h3>Chi tiết sản phẩm</h3>
        <ul>
            <li>Thân giày: da tổng hợp cao cấp</li>
            <li>Lót giày thoáng khí, tháo rời dễ dàng</li>
            <li>Dế cao su bền bỉ, bám tốt</li>
            <li>Phom tiêu chuẩn - chọn size thường mang</li>
        </ul>
    </section>

    <section>
        <h2>Có thể bạn thích</h2>

        <article>
            <img src = "https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3">
            <h3>Runner 02</h3>
            <p>đen/trắng</p>
            <p>1.590.000đ</p>
        </article>

        <article>
            <img src = "https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3">
            <h3>Retro 03</h3>
            <p>be</p>
            <p>1.390.000đ</p>
        </article>

        <article>
            <img src = "https://tse1.mm.bing.net/th/id/OIP.mr-Wb2i8LH9wtaGB-rh6OgHaE7?r=0&rs=1&pid=ImgDetMain&o=7&rm=3">
            <h3>Motion</h3>
            <p>xám</p>
            <p>1.790.000đ</p>
        </article>

    </section>


</main>

<c:import url="footer.html" charEncoding="UTF-8"/>
