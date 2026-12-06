
// ScrollReveal options
const scrollRevealOption = {
  distance: "50px",
  origin: "bottom",
  duration: 1200, // Slightly longer duration for smoother effects
  easing: 'cubic-bezier(0.42, 0, 0.58, 1)', // Gentle easing for gentlemanly style
};

// Reveal for the logo
ScrollReveal().reveal(".logo-container .logo", {
  ...scrollRevealOption,
  opacity: 0,
  scale: 0.9, // Slight scale for elegance
  afterReveal: function(el) {
    // Change background color after reveal for more impact
    el.parentElement.style.backgroundColor = '#2c2c2c'; // Darker charcoal for a sleek look
  }
});

// Reveal for the title word
ScrollReveal().reveal(".title-and-image .title-container-word", {
  ...scrollRevealOption,
  origin: "left",
  distance: "100px", // Reduced distance for a more subtle effect
  opacity: 0,
  easing: 'ease-out', // Smoother easing for a more elegant effect
});

// Reveal for the "Timepieces" span with a bit more flair
ScrollReveal().reveal(".title-container-word span", {
  ...scrollRevealOption,
  origin: "left",
  distance: "120px",
  opacity: 0,
  rotate: { x: 0, y: 0, z: 15 }, // More rotation for emphasis on "Timepieces"
  scale: 0.85, // Slightly more scaling for impact
  easing: 'cubic-bezier(0.6, -0.28, 0.735, 0.045)',
  delay: 500,
 });

// Reveal for the title image with a contrasting rotation
ScrollReveal().reveal(".title-container-image img", {
  ...scrollRevealOption,
  origin: "right",
  distance: "120px",
  opacity: 0,
  rotate: { x: 0, y: 0, z: -10 }, // Opposite rotation for contrast
  scale: 1.05, // Slightly larger scale for a fantasy feel
  easing: 'cubic-bezier(0.6, -0.28, 0.735, 0.045)',
  delay: 1000,
});

// Reveal for the search bar with a slight background color change
ScrollReveal().reveal(".search-bar-icon", {
  ...scrollRevealOption,
  origin: "top", // The search bar will move down from the top
  distance: "85px", // Slightly more distance for a pronounced entrance
  opacity: 0,
  scale: 0.95, // Slight scaling for subtle elegance
  rotate: { x: 0, y: 0, z: 5 }, // Very slight rotation
  easing: 'cubic-bezier(0.6, -0.28, 0.735, 0.045)',
  delay: 700, // Timing to synchronize with other elements
  afterReveal: function(el) {
    el.classList.add('revealed'); // Add 'revealed' class to trigger background color change
  }
});

const storeContainer = document.querySelector('.store-container');

let isDown = false;
let startX;
let scrollLeft;

storeContainer.addEventListener('mousedown', (e) => {
    isDown = true;
    storeContainer.classList.add('active');
    startX = e.pageX - storeContainer.offsetLeft;
    scrollLeft = storeContainer.scrollLeft;
});

storeContainer.addEventListener('mouseleave', () => {
    isDown = false;
    storeContainer.classList.remove('active');
});

storeContainer.addEventListener('mouseup', () => {
    isDown = false;
    storeContainer.classList.remove('active');
});

storeContainer.addEventListener('mousemove', (e) => {
    if(!isDown) return; // Stop the function from running
    e.preventDefault();
    const x = e.pageX - storeContainer.offsetLeft;
    const walk = (x - startX) * 2; // The number 2 determines the scroll speed
    storeContainer.scrollLeft = scrollLeft - walk;
});
document.querySelectorAll('.dropdown-content').forEach(el => {
    el.style.zIndex = '200'; // Ensure dropdown is on top
  });
  //image changing
  //Scroll dropdown
  
    

