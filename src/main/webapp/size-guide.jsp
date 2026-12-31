<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="description" content="Hướng dẫn đo chiều dài bàn chân và tra bảng size Nike, adidas cùng Stryde. Chọn đúng size, thoải mái trong từng bước chân.">
    <title>Hướng dẫn chọn size giày | Stryde</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/common.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/footer.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/size-guide.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:opsz,wght,FILL,GRAD@20..48,400,0,0">
</head>
<body class="size-guide-page">
<a class="sg-skip" href="#size-guide">Đến nội dung hướng dẫn</a>
<c:import url="/header.jsp" charEncoding="UTF-8"/>

<main id="size-guide" class="container sg-main">
    <nav class="sg-breadcrumb" aria-label="Đường dẫn">
        <a href="${pageContext.request.contextPath}/home.jsp">Trang chủ</a>
        <span aria-hidden="true">/</span>
        <span aria-current="page">Hướng dẫn chọn size</span>
    </nav>

    <section class="sg-hero" aria-labelledby="sg-title">
        <div class="sg-hero-copy">
            <p class="sg-eyebrow">STRYDE / SIZE GUIDE</p>
            <h1 id="sg-title">Vừa vặn hơn.<br>Tự do từng bước.</h1>
            <p>Một đôi giày phù hợp bắt đầu từ đúng kích cỡ. Dành ít phút đo chân và tìm size dành cho bạn.</p>
            <a href="#bang-size" class="sg-button">Tra bảng size <span aria-hidden="true">↗</span></a>
            <a href="#cach-do" class="sg-text-link">Chưa biết số đo? Bắt đầu tại đây <span aria-hidden="true">↓</span></a>
        </div>
        <figure class="sg-measure-visual">
            <span class="sg-visual-label">ĐO ĐÚNG. CHỌN CHUẨN.</span>
            <svg viewBox="0 0 440 350" role="img" aria-labelledby="sg-foot-title sg-foot-desc">
                <title id="sg-foot-title">Minh họa đo chiều dài bàn chân</title>
                <desc id="sg-foot-desc">Đánh dấu điểm xa nhất ở gót và đầu ngón chân dài nhất, sau đó đo khoảng cách giữa hai điểm.</desc>
                <defs>
                    <pattern id="sg-grid" width="22" height="22" patternUnits="userSpaceOnUse"><path d="M22 0H0V22" fill="none" stroke="#deded9" stroke-width="0.7"/></pattern>
                    <marker id="sg-arrow" viewBox="0 0 10 10" refX="5" refY="5" markerWidth="5" markerHeight="5" orient="auto-start-reverse"><path d="M0 0 10 5 0 10Z" fill="#282828"/></marker>
                </defs>
                <rect x="65" y="22" width="295" height="300" rx="2" fill="url(#sg-grid)"/>
                <g transform="rotate(16 220 175)">
                    <path d="M196 287C175 281 172 259 181 232C193 198 187 187 177 166C166 142 172 112 184 98C190 90 195 91 200 100L201 70C202 56 216 52 221 66L224 57C229 45 242 47 244 61L247 75C254 63 267 68 267 81L267 96C279 88 287 98 283 111L277 131C292 131 291 145 284 160C274 184 254 200 248 224C243 247 252 270 238 283C227 294 207 293 196 287Z" fill="#fafaf7" stroke="#343432" stroke-width="2.2" stroke-linejoin="round"/>
                    <path d="M200 105C213 112 219 130 215 146M189 174C207 178 222 179 240 170M196 257C205 249 223 249 234 259" fill="none" stroke="#cdcdc6" stroke-width="1.6" stroke-linecap="round"/>
                </g>
                <path d="M143 49H326M143 296H326" fill="none" stroke="#9a9a92" stroke-dasharray="4 5"/>
                <path d="M319 56V289" fill="none" stroke="#282828" stroke-width="1.2" marker-start="url(#sg-arrow)" marker-end="url(#sg-arrow)"/>
                <rect x="303" y="138" width="32" height="66" rx="16" fill="#eeeee9"/>
                <text x="324" y="171" text-anchor="middle" transform="rotate(-90 324 171)" fill="#333" font-size="11" font-family="sans-serif" letter-spacing="2">CM</text>
                <circle cx="242" cy="49" r="3.5" fill="#333"/>
                <circle cx="193" cy="296" r="3.5" fill="#333"/>
            </svg>
            <figcaption>Chiều dài bàn chân · Từ gót đến ngón dài nhất</figcaption>
        </figure>
    </section>

    <nav class="sg-section-nav" aria-label="Nội dung hướng dẫn">
        <a href="#cach-do"><span>01</span> Cách đo chân</a>
        <a href="#bang-size"><span>02</span> Bảng size</a>
        <a href="#luu-y"><span>03</span> Lưu ý khi chọn</a>
        <a href="#hoi-dap"><span>04</span> Câu hỏi thường gặp</a>
    </nav>

    <section id="cach-do" class="sg-section" aria-labelledby="sg-measure-title">
        <div class="sg-section-heading">
            <div><p class="sg-eyebrow">01 / BẮT ĐẦU TỪ SỐ ĐO</p><h2 id="sg-measure-title">Đo chân tại nhà, chỉ 3 bước.</h2></div>
            <p>Chuẩn bị giấy, bút và thước.<br>Nên đo vào cuối ngày.</p>
        </div>
        <ol class="sg-steps">
            <li><span class="sg-step-number">01</span><h3>Đặt chân lên giấy</h3><p>Cố định giấy trên sàn phẳng. Đứng lên giấy, phân bố trọng lượng đều trên hai chân.</p></li>
            <li><span class="sg-step-number">02</span><h3>Đánh dấu &amp; đo</h3><p>Giữ bút thẳng, đánh dấu gót và đầu ngón dài nhất. Đo khoảng cách bằng centimet.</p></li>
            <li><span class="sg-step-number">03</span><h3>Lấy số đo lớn hơn</h3><p>Đo cả hai chân. Dùng chiều dài lớn hơn để đối chiếu bảng của đúng thương hiệu.</p></li>
        </ol>
        <p class="sg-inline-note"><span aria-hidden="true">↳</span> Ghi lại số đo thực tế. Không tự cộng thêm centimet khi tra cột chiều dài bàn chân.</p>
    </section>

    <section id="bang-size" class="sg-section" aria-labelledby="sg-chart-title">
        <div class="sg-section-heading">
            <div><p class="sg-eyebrow">02 / TÌM KÍCH CỠ CỦA BẠN</p><h2 id="sg-chart-title">Đúng hãng. Đúng bảng size.</h2></div>
            <p>Bảng tham khảo giày người lớn.<br>Cùng size EU có thể khác nhau giữa các hãng.</p>
        </div>

        <fieldset class="sg-charts">
            <legend class="sg-sr-only">Chọn thương hiệu để xem bảng size</legend>
            <input class="sg-brand-radio" type="radio" id="sg-adidas" name="size-brand" checked>
            <label class="sg-brand-label" for="sg-adidas">adidas</label>
            <input class="sg-brand-radio" type="radio" id="sg-nike" name="size-brand">
            <label class="sg-brand-label" for="sg-nike">Nike</label>

            <div class="sg-chart-panel sg-chart-adidas">
                <div class="sg-chart-intro"><h3>Bảng size adidas</h3><span>Đơn vị đo: cm</span></div>
                <p id="sg-adidas-note" class="sg-chart-note">Tra bằng <strong>chiều dài bàn chân thực tế</strong> (heel-to-toe). Giữ nguyên size lẻ của hãng, không làm tròn sang size EU khác.</p>
                <div class="sg-table-scroll" tabindex="0" role="region" aria-label="Bảng size adidas, có thể cuộn ngang" aria-describedby="sg-adidas-note">
                    <table>
                        <caption class="sg-sr-only">Quy đổi chiều dài bàn chân sang size EU, US nam và US nữ của adidas</caption>
                        <thead><tr><th scope="col">Bàn chân (cm)</th><th scope="col">EU</th><th scope="col">US nam</th><th scope="col">US nữ</th></tr></thead>
                        <tbody>
                        <tr><th scope="row">22,9</th><td>37 ⅓</td><td>5</td><td>6</td></tr>
                        <tr><th scope="row">23,3</th><td>38</td><td>5.5</td><td>6.5</td></tr>
                        <tr><th scope="row">23,8</th><td>38 ⅔</td><td>6</td><td>7</td></tr>
                        <tr><th scope="row">24,2</th><td>39 ⅓</td><td>6.5</td><td>7.5</td></tr>
                        <tr><th scope="row">24,6</th><td>40</td><td>7</td><td>8</td></tr>
                        <tr><th scope="row">25,0</th><td>40 ⅔</td><td>7.5</td><td>8.5</td></tr>
                        <tr><th scope="row">25,5</th><td>41 ⅓</td><td>8</td><td>9</td></tr>
                        <tr><th scope="row">25,9</th><td>42</td><td>8.5</td><td>9.5</td></tr>
                        <tr><th scope="row">26,3</th><td>42 ⅔</td><td>9</td><td>10</td></tr>
                        <tr><th scope="row">26,7</th><td>43 ⅓</td><td>9.5</td><td>10.5</td></tr>
                        <tr><th scope="row">27,1</th><td>44</td><td>10</td><td>11</td></tr>
                        <tr><th scope="row">27,6</th><td>44 ⅔</td><td>10.5</td><td>11.5</td></tr>
                        </tbody>
                    </table>
                </div>
                <p class="sg-chart-source">Nguồn: <a href="https://www.adidas.com/us/help/size_charts/men-shoes" target="_blank" rel="noopener noreferrer">Bảng kích cỡ chính thức của adidas <span aria-hidden="true">↗</span><span class="sg-sr-only"> (mở tab mới)</span></a></p>
            </div>

            <div class="sg-chart-panel sg-chart-nike">
                <div class="sg-chart-intro"><h3>Bảng quy đổi Nike</h3><span>Hệ size người lớn</span></div>
                <p id="sg-nike-note" class="sg-chart-note"><strong>CM trên nhãn giày không phải chiều dài bàn chân.</strong> Bảng này dùng đối chiếu nhãn Nike đang có; khi đo chân mới, xem hướng dẫn chính thức của hãng.</p>
                <div class="sg-table-scroll" tabindex="0" role="region" aria-label="Bảng quy đổi nhãn Nike, có thể cuộn ngang" aria-describedby="sg-nike-note">
                    <table>
                        <caption class="sg-sr-only">Quy đổi nhãn CM/JP sang size EU, US nam và US nữ của Nike</caption>
                        <thead><tr><th scope="col">CM / JP trên nhãn</th><th scope="col">EU</th><th scope="col">US nam</th><th scope="col">US nữ</th></tr></thead>
                        <tbody>
                        <tr><th scope="row">23,5</th><td>37.5</td><td>5</td><td>6.5</td></tr>
                        <tr><th scope="row">24</th><td>38</td><td>5.5</td><td>7</td></tr>
                        <tr><th scope="row">24</th><td>38.5</td><td>6</td><td>7.5</td></tr>
                        <tr><th scope="row">24,5</th><td>39</td><td>6.5</td><td>8</td></tr>
                        <tr><th scope="row">25</th><td>40</td><td>7</td><td>8.5</td></tr>
                        <tr><th scope="row">25,5</th><td>40.5</td><td>7.5</td><td>9</td></tr>
                        <tr><th scope="row">26</th><td>41</td><td>8</td><td>9.5</td></tr>
                        <tr><th scope="row">26,5</th><td>42</td><td>8.5</td><td>10</td></tr>
                        <tr><th scope="row">27</th><td>42.5</td><td>9</td><td>10.5</td></tr>
                        <tr><th scope="row">27,5</th><td>43</td><td>9.5</td><td>11</td></tr>
                        <tr><th scope="row">28</th><td>44</td><td>10</td><td>11.5</td></tr>
                        <tr><th scope="row">28,5</th><td>44.5</td><td>10.5</td><td>12</td></tr>
                        </tbody>
                    </table>
                </div>
                <p class="sg-chart-source">Nguồn: <a href="https://www.nike.com/size-fit/mens-footwear" target="_blank" rel="noopener noreferrer">Bảng kích cỡ chính thức của Nike <span aria-hidden="true">↗</span><span class="sg-sr-only"> (mở tab mới)</span></a></p>
            </div>
        </fieldset>
        <p class="sg-inline-note"><span aria-hidden="true">ⓘ</span> Chỉ hiển thị một phần dải size của hãng. Size trong bảng không đồng nghĩa sản phẩm tại Stryde đang có hàng.</p>
    </section>

    <section id="luu-y" class="sg-fit-section sg-section" aria-labelledby="sg-fit-title">
        <div class="sg-fit-heading"><p class="sg-eyebrow">03 / VỪA VẶN LÀ CẢM GIÁC</p><h2 id="sg-fit-title">Đừng chỉ nhìn<br>vào con số.</h2><p>Đối chiếu thêm thông tin phom giày ở trang sản phẩm trước khi quyết định.</p></div>
        <div class="sg-fit-notes">
            <article><span aria-hidden="true">01</span><div><h3>Chọn đúng bảng của hãng</h3><p>Không mặc định size quen thuộc sẽ phù hợp với mọi thương hiệu hoặc mọi mẫu giày.</p></div></article>
            <article><span aria-hidden="true">02</span><div><h3>Đọc đúng loại số đo</h3><p>Chiều dài bàn chân, chiều dài lót và CM trên nhãn là những thông tin khác nhau.</p></div></article>
            <article><span aria-hidden="true">03</span><div><h3>Kiểm tra size có sẵn</h3><p>Nếu sản phẩm không có đúng size cần tìm, đừng tự làm tròn số chỉ để chọn một size còn hàng.</p></div></article>
        </div>
    </section>

    <section id="hoi-dap" class="sg-section sg-faq" aria-labelledby="sg-faq-title">
        <div class="sg-section-heading"><div><p class="sg-eyebrow">04 / GIẢI ĐÁP NHANH</p><h2 id="sg-faq-title">Bạn có thể đang băn khoăn.</h2></div></div>
        <details><summary>Hai chân có chiều dài khác nhau thì chọn thế nào?</summary><p>Dùng số đo của chân dài hơn để tra bảng. Đừng lấy trung bình hai số đo.</p></details>
        <details><summary>Số đo nằm giữa hai size thì sao?</summary><p>Xem hướng dẫn của đúng hãng và mẫu giày. Nike khuyến nghị chọn size lớn hơn khi số đo nằm giữa hai mức.</p></details>
        <details><summary>Tại sao Nike và adidas không cùng một bảng size?</summary><p>Mỗi hãng có bảng quy đổi riêng. Luôn kiểm tra tên hãng và tiêu đề cột trước khi đối chiếu.</p></details>
        <details><summary>Có dùng bảng này cho giày trẻ em không?</summary><p>Không. Trang này trích bảng giày người lớn; giày trẻ em cần bảng kích cỡ riêng của hãng.</p></details>
    </section>

    <section class="sg-bottom-cta" aria-labelledby="sg-ready-title"><div><p class="sg-eyebrow">SẴN SÀNG CHO BƯỚC TIẾP THEO</p><h2 id="sg-ready-title">Tìm đôi giày dành cho bạn.</h2></div><a href="${pageContext.request.contextPath}/product" class="sg-button">Khám phá sản phẩm <span aria-hidden="true">↗</span></a></section>
    <p class="sg-editorial-note">Nội dung tổng hợp từ hướng dẫn Nike và adidas, đối chiếu ngày 31/12/2026. Bảng size mang tính tham khảo; ưu tiên hướng dẫn riêng của mẫu giày và thông tin mới nhất từ hãng.</p>
</main>

<c:import url="/footer.jsp" charEncoding="UTF-8"/>
</body>
</html>
