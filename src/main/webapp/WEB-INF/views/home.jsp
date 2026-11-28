
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>LetSetGo - Book Your Bus Journey</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/style.css">
</head>

<body>

<jsp:include page="header.jsp"/>

<!-- Hero Section -->
<section class="hero">

    <div class="hero-content">

        <span class="hero-tag">YOUR JOURNEY STARTS HERE</span>

        <h1>
            Travel More.<br>
            Worry Less.
        </h1>

        <p>
            Discover amazing destinations and book your bus tickets
            with comfort, convenience and confidence.
        </p>

        <a href="${pageContext.request.contextPath}/search"
           class="hero-button">
            Find Your Bus <span>→</span>
        </a>

    </div>

    <div class="hero-overlay"></div>

</section>


<!-- Search Section -->
<section class="search-section">

    <div class="search-heading">
        <h2>Where would you like to go?</h2>
        <p>Find the perfect bus for your next journey.</p>
    </div>

    <form action="${pageContext.request.contextPath}/search"
          method="get"
          class="search-box">

        <div class="search-field">
            <label>FROM</label>
            <input type="text"
                   name="from"
                   placeholder="Enter departure city">
        </div>

        <div class="search-field">
            <label>TO</label>
            <input type="text"
                   name="to"
                   placeholder="Enter destination city">
        </div>

        <div class="search-field">
            <label>JOURNEY DATE</label>
            <input type="date" name="date">
        </div>

        <button type="submit" class="search-button">
            Search Buses
        </button>

    </form>

</section>


<!-- Benefits Section -->
<section class="benefits-section">

    <div class="section-heading">
        <span>WHY BUSGO?</span>
        <h2>Travel made simple</h2>
        <p>Everything you need for a comfortable journey.</p>
    </div>

    <div class="benefit-grid">

        <div class="benefit-card">
            <div class="benefit-icon">🚌</div>
            <h3>Easy Booking</h3>
            <p>Find and book your bus tickets in just a few simple steps.</p>
        </div>

        <div class="benefit-card">
            <div class="benefit-icon">💺</div>
            <h3>Choose Your Seat</h3>
            <p>Select your preferred seat and enjoy your journey.</p>
        </div>

        <div class="benefit-card">
            <div class="benefit-icon">🔒</div>
            <h3>Secure Booking</h3>
            <p>Enjoy a simple and reliable online booking experience.</p>
        </div>

    </div>

</section>


<!-- Popular Routes -->
<section class="routes-section">

    <div class="section-heading">
        <span>EXPLORE INDIA</span>
        <h2>Popular Destinations</h2>
        <p>Explore some popular travel destinations.</p>
    </div>

    <div class="routes-grid">

        <div class="route-card">
            <div class="route-image route-mumbai"></div>
            <div class="route-info">
                <h3>Mumbai</h3>
                <p>Explore the city of dreams.</p>
            </div>
        </div>

        <div class="route-card">
            <div class="route-image route-pune"></div>
            <div class="route-info">
                <h3>Pune</h3>
                <p>Discover culture and adventure.</p>
            </div>
        </div>

        <div class="route-card">
            <div class="route-image route-goa"></div>
            <div class="route-info">
                <h3>Goa</h3>
                <p>Enjoy beaches and beautiful views.</p>
            </div>
        </div>

    </div>

</section>


<!-- Call to Action -->
<section class="cta-section">
    <h2>Ready for your next adventure?</h2>
    <p>Book your bus journey today with BusGo.</p>

    <a href="${pageContext.request.contextPath}/search"
       class="hero-button">
        Book Your Journey →
    </a>
</section>


<!-- Footer -->
<footer class="footer">
    <h2>BusGo</h2>
    <p>Your journey, our priority.</p>
    <p class="copyright">
        © 2026 BusGo. Student Demo Project.
    </p>
</footer>

</body>
</html>
