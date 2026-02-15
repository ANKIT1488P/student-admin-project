



/* PASSWORD TOGGLE */
function togglePassword(inputId, icon) {
  const input = document.getElementById(inputId);
  if (!input) return;

  if (input.type === "password") {
    input.type = "text";
    icon.classList.replace("fa-eye", "fa-eye-slash");
  } else {
    input.type = "password";
    icon.classList.replace("fa-eye-slash", "fa-eye");
  }
}

/* SIGNUP MESSAGE */
const params = new URLSearchParams(window.location.search);
const msg = document.getElementById("msg");

if (msg) {
  if (params.get("success") === "true") {
    msg.innerHTML =
      "<span style='color:green;font-weight:600'>Account created successfully. Please login.</span>";
  }
  if (params.get("error") === "exists") {
    msg.innerHTML =
      "<span style='color:red;font-weight:600'>Account already exists.</span>";
  }
}

/* FORGOT PASSWORD (UI READY) */
function sendResetLink() {
  const email = document.getElementById("resetEmail").value;
  if (!email) {
    alert("Please enter registered email");
    return;
  }
  alert("Password reset link will be sent (feature under development)");
}


/* =========================================================
   COURSE LOAD (STUDENT FORM)
========================================================= */
document.addEventListener("DOMContentLoaded", function () {

  const courseSelect = document.getElementById("courseSelect");
  if (!courseSelect) return;

  fetch("CourseListServlet")
    .then(res => res.json())
    .then(data => {

      courseSelect.innerHTML = "<option value=''>Select Course</option>";

      data.forEach(course => {
        const opt = document.createElement("option");
        opt.value = course.id;
        opt.textContent = course.name;
        opt.dataset.fee = course.fee;
        courseSelect.appendChild(opt);
      });
    });

  /* =========================================================
     COURSE CHANGE → SUBJECT LOAD (FIXED)
  ========================================================= */
  courseSelect.addEventListener("change", function () {

    const courseId = this.value;

    const selectedOption = this.options[this.selectedIndex];
    const fee = selectedOption ? selectedOption.dataset.fee : "";

    document.getElementById("totalFee").value = fee;
    document.getElementById("paidFee").value = "";
    document.getElementById("remainingFee").value = "";

    const subjectSelect = document.getElementById("subjectSelect");
    subjectSelect.innerHTML = "<option value=''>Select Subject</option>";

    if (!courseId) return;

    fetch("SubjectListServlet?courseId=" + courseId)
      .then(res => res.json())
      .then(data => {
        data.forEach(sub => {
          const opt = document.createElement("option");
          opt.value = sub.id;
          opt.textContent = sub.name;
          subjectSelect.appendChild(opt);
        });
      });
  });
});

/* =========================================================
   FEE CALCULATION
========================================================= */
function calculateRemaining() {
  const total = Number(document.getElementById("totalFee").value || 0);
  const paid = Number(document.getElementById("paidFee").value || 0);

  if (paid > total) {
    alert("Paid fee cannot be greater than total fee");
    document.getElementById("paidFee").value = "";
    document.getElementById("remainingFee").value = "";
    return;
  }

  document.getElementById("remainingFee").value = total - paid;
}

/* =========================================================
   CAMERA + PHOTO
========================================================= */
/* ================= CAMERA ================= */
let stream = null;

function startCamera() {
  navigator.mediaDevices.getUserMedia({ video: true })
    .then(s => {
      stream = s;
      const cam = document.getElementById("camera");
      cam.hidden = false;
      cam.srcObject = s;
    })
    .catch(() => alert("Camera permission denied"));
}

function capturePhoto() {
  const cam = document.getElementById("camera");
  const canvas = document.createElement("canvas");

  canvas.width = 300;
  canvas.height = 300;

  const ctx = canvas.getContext("2d");
  ctx.drawImage(cam, 0, 0, 300, 300);

  const base64 = canvas.toDataURL("image/png");

  // preview
  document.getElementById("preview").src = base64;

  // 🔥 send to backend
  document.getElementById("cameraPhoto").value = base64;

  cam.hidden = true;
  if (stream) stream.getTracks().forEach(t => t.stop());
}

function uploadPhoto(event) {
  const file = event.target.files[0];
  if (file) {
    document.getElementById("preview").src =
      URL.createObjectURL(file);

    // clear camera photo
    document.getElementById("cameraPhoto").value = "";
  }
}


/* ================= SIGNUP → BACK TO CORRECT LOGIN ================= */


const backLink = document.getElementById("backToLogin");
const urlParams = new URLSearchParams(window.location.search);
const from = urlParams.get("from");


const roleField = document.getElementById("roleField");
if (roleField && from) {
  roleField.value = from;
}

if (backLink) {
  backLink.addEventListener("click", () => {
    if (from === "admin") {
      window.location.href = "admin-login.html";
    } else {
      window.location.href = "student-login.html";
    }
  });
}





// ===== SHOW SUCCESS POPUP AFTER SUBMIT =====
document.addEventListener("DOMContentLoaded", () => {
  const params = new URLSearchParams(window.location.search);

  if (params.get("success") === "true") {
    const modal = document.getElementById("successModal");
    if (modal) modal.style.display = "flex";

    // URL clean so reload pe repeat na ho
    window.history.replaceState({}, document.title, window.location.pathname);
  }
});

function closeModal() {
  document.getElementById("successModal").style.display = "none";
}

/* ===== ROLE AUTO SET FINAL ===== */
window.onload = function () {

  const roleField = document.getElementById("roleField");
  const params = new URLSearchParams(window.location.search);
  const from = params.get("from");

  console.log("FROM =", from);

  if (roleField) {
    if (from === "admin") {
      roleField.value = "admin";
    } else {
      roleField.value = "student";
    }
  }

  console.log("ROLE SET =", roleField.value);
};


// ===== AFTER SIGNUP SHOW CORRECT LOGIN =====
window.onload = function () {

  const params = new URLSearchParams(window.location.search);
  const from = params.get("from");
  const loginLink = document.getElementById("loginLink");

  if(loginLink){
    if(from === "admin"){
      loginLink.innerHTML =
        "<a href='admin-login.html'>Go to Admin Login</a>";
    }else{
      loginLink.innerHTML =
        "<a href='student-login.html'>Go to Student Login</a>";
    }
  }

  // role hidden field set
  const roleField = document.getElementById("roleField");
  if(roleField){
    if(from === "admin") roleField.value="admin";
    else roleField.value="student";
  }
};

/* 🔥 SHOW CORRECT LOGIN LINK */
const roleSelect = document.getElementById("roleSelect");
const loginLink = document.getElementById("loginLink");

if(roleSelect){   // 🔥 VERY IMPORTANT FIX
  roleSelect.addEventListener("change", function(){

    if(this.value === "student"){
      loginLink.innerHTML =
      "<a href='student-login.html'>Go to Student Login</a>";
    }
    else if(this.value === "admin"){
      loginLink.innerHTML =
      "<a href='admin-login.html'>Go to Admin Login</a>";
    }
    else{
      loginLink.innerHTML = "";
    }

  });
}
/* ===== ROLE BASED LOGIN LINK ON SIGNUP ===== */
document.addEventListener("DOMContentLoaded", function () {

  const roleSelect = document.getElementById("roleSelect");
  const loginLink = document.getElementById("loginLink");

  if(!roleSelect) return;

  roleSelect.addEventListener("change", function(){

    if(this.value === "student"){
      loginLink.innerHTML =
      "<a href='student-login.html'>Go to Student Login</a>";
    }
    else if(this.value === "admin"){
      loginLink.innerHTML =
      "<a href='admin-login.html'>Go to Admin Login</a>";
    }
    else{
      loginLink.innerHTML = "Select role to see login";
    }

  });

});

// 🔥 signup success message show
document.addEventListener("DOMContentLoaded", function () {
  const params = new URLSearchParams(window.location.search);
  const msg = document.getElementById("msg");

  if (!msg) return;

  if (params.get("signup") === "success") {
    msg.innerHTML = "✅ Account created successfully. Please login.";
    msg.style.color = "green";
    msg.style.fontWeight = "600";
  }
});

