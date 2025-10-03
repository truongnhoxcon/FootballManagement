/*!
* Football Management System - Scripts
* Version 2.0 - 2025
*/

document.addEventListener('DOMContentLoaded', function() {
    
    // ===================================
    // INITIALIZE AOS ANIMATION
    // ===================================
    AOS.init({
        duration: 1000,
        once: true,
        offset: 100,
        easing: 'ease-in-out'
    });

    // ===================================
    // NAVBAR SCROLL EFFECT
    // ===================================
    const navbar = document.getElementById('mainNav');
    const scrollTop = document.getElementById('scrollTop');
    
    function handleScroll() {
        if (window.scrollY > 100) {
            navbar.classList.add('navbar-scrolled');
            if (scrollTop) {
                scrollTop.classList.add('show');
            }
        } else {
            navbar.classList.remove('navbar-scrolled');
            if (scrollTop) {
                scrollTop.classList.remove('show');
            }
        }
    }
    
    window.addEventListener('scroll', handleScroll);
    handleScroll(); // Initial check

    // ===================================
    // SCROLL TO TOP BUTTON
    // ===================================
    if (scrollTop) {
        scrollTop.addEventListener('click', function() {
            window.scrollTo({
                top: 0,
                behavior: 'smooth'
            });
        });
    }

    // ===================================
    // SMOOTH SCROLL FOR ANCHOR LINKS
    // ===================================
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            const href = this.getAttribute('href');
            
            // Skip empty href and page-top
            if (href === '#' || href === '') {
                e.preventDefault();
                return;
            }
            
            const target = document.querySelector(href);
            
            if (target) {
                e.preventDefault();
                
                const navbarHeight = navbar.offsetHeight;
                const targetPosition = target.offsetTop - navbarHeight - 20;
                
                window.scrollTo({
                    top: targetPosition,
                    behavior: 'smooth'
                });
                
                // Close mobile menu if open
                const navbarCollapse = document.querySelector('.navbar-collapse');
                if (navbarCollapse && navbarCollapse.classList.contains('show')) {
                    const navbarToggler = document.querySelector('.navbar-toggler');
                    if (navbarToggler) {
                        navbarToggler.click();
                    }
                }
            }
        });
    });

    // ===================================
    // ACTIVE NAVIGATION ON SCROLL
    // ===================================
    const sections = document.querySelectorAll('section[id], header[id]');
    const navLinks = document.querySelectorAll('.nav-link');
    
    function setActiveNav() {
        let current = '';
        
        sections.forEach(section => {
            const sectionTop = section.offsetTop;
            const sectionHeight = section.offsetHeight;
            
            if (window.scrollY >= (sectionTop - navbar.offsetHeight - 100)) {
                current = section.getAttribute('id');
            }
        });
        
        navLinks.forEach(link => {
            link.classList.remove('active');
            const href = link.getAttribute('href');
            if (href && href.substring(1) === current) {
                link.classList.add('active');
            }
        });
    }
    
    window.addEventListener('scroll', setActiveNav);
    setActiveNav(); // Initial check

    // ===================================
    // CONTACT FORM HANDLING
    // ===================================
    const contactForm = document.getElementById('contactForm');
    
    if (contactForm) {
        contactForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Get form values
            const name = document.getElementById('name').value.trim();
            const email = document.getElementById('email').value.trim();
            const phone = document.getElementById('phone').value.trim();
            const message = document.getElementById('message').value.trim();
            
            // Simple validation
            if (!name || !email || !phone || !message) {
                showMessage('submitErrorMessage', 'Vui lòng điền đầy đủ thông tin!');
                return;
            }
            
            // Email validation
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(email)) {
                showMessage('submitErrorMessage', 'Email không hợp lệ!');
                return;
            }
            
            // Success
            showMessage('submitSuccessMessage', 'Gửi tin nhắn thành công!');
            contactForm.reset();
            
            // Hide success message after 5 seconds
            setTimeout(() => {
                hideMessage('submitSuccessMessage');
            }, 5000);
            
            console.log('Form submitted:', { name, email, phone, message });
        });
    }
    
    function showMessage(elementId, text) {
        const element = document.getElementById(elementId);
        if (element) {
            if (text) {
                element.textContent = text;
            }
            element.classList.remove('d-none');
            
            // Hide other messages
            if (elementId === 'submitSuccessMessage') {
                hideMessage('submitErrorMessage');
            } else {
                hideMessage('submitSuccessMessage');
            }
        }
    }
    
    function hideMessage(elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.classList.add('d-none');
        }
    }

    // ===================================
    // COUNTER ANIMATION (Stats Section)
    // ===================================
    const stats = document.querySelectorAll('.stat-box h3');
    let hasAnimated = false;
    
    function animateCounters() {
        const statsSection = document.getElementById('stats');
        if (!statsSection || hasAnimated) return;
        
        const sectionTop = statsSection.offsetTop;
        const sectionHeight = statsSection.offsetHeight;
        const triggerPoint = window.scrollY + window.innerHeight - 200;
        
        if (triggerPoint > sectionTop && triggerPoint < sectionTop + sectionHeight) {
            hasAnimated = true;
            
            stats.forEach(stat => {
                const target = parseInt(stat.textContent);
                const duration = 2000;
                const increment = target / (duration / 16);
                let current = 0;
                
                const updateCounter = () => {
                    current += increment;
                    if (current < target) {
                        stat.textContent = Math.ceil(current) + '+';
                        requestAnimationFrame(updateCounter);
                    } else {
                        stat.textContent = target + '+';
                    }
                };
                
                updateCounter();
            });
        }
    }
    
    window.addEventListener('scroll', animateCounters);
    animateCounters(); // Initial check

    // ===================================
    // PARALLAX EFFECT FOR HERO
    // ===================================
    const heroSection = document.querySelector('.hero-section');
    
    if (heroSection) {
        window.addEventListener('scroll', function() {
            const scrolled = window.scrollY;
            const parallax = scrolled * 0.5;
            heroSection.style.transform = `translateY(${parallax}px)`;
        });
    }

    // ===================================
    // LOADING ANIMATION
    // ===================================
    window.addEventListener('load', function() {
        document.body.classList.add('loaded');
    });

    // ===================================
    // MANAGEMENT CARDS HOVER EFFECT
    // ===================================
    const managementCards = document.querySelectorAll('.management-card');
    
    managementCards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.zIndex = '10';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.zIndex = '1';
        });
    });

    // ===================================
    // FEATURE CARDS ANIMATION
    // ===================================
    const featureCards = document.querySelectorAll('.feature-card');
    
    featureCards.forEach((card, index) => {
        card.style.animationDelay = `${index * 0.1}s`;
    });

    // ===================================
    // RESPONSIVE NAVIGATION
    // ===================================
    const navbarToggler = document.querySelector('.navbar-toggler');
    const navbarCollapse = document.querySelector('.navbar-collapse');
    
    if (navbarToggler && navbarCollapse) {
        // Close navbar when clicking outside
        document.addEventListener('click', function(e) {
            if (!navbar.contains(e.target) && navbarCollapse.classList.contains('show')) {
                navbarToggler.click();
            }
        });
    }

    // ===================================
    // CONSOLE LOG
    // ===================================
    console.log('%c⚽ Football Management System', 'color: #22c55e; font-size: 20px; font-weight: bold;');
    console.log('%cVersion 2.0 - 2025', 'color: #6b7280; font-size: 12px;');
    console.log('%cBuilt with ❤️ and Spring Boot', 'color: #16a34a; font-size: 12px;');

});
