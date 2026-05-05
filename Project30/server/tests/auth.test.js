const request = require("supertest");
const express = require("express");
const cors = require("cors");
const { createTestUser, clearTestDatabase } = require("./helpers/testSetup");

if (process.env.NODE_ENV === "test") {
  require("dotenv").config({ path: ".env.test" });
} else {
  require("dotenv").config();
}

const authRoutes = require("../routes/auth");
const categoryRoutes = require("../routes/categories");

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.get("/api/health", (req, res) => {
  res.json({
    status: "ok",
    timestamp: new Date().toISOString(),
    message: "校园跑腿代办平台API服务运行正常",
  });
});

app.use("/api/auth", authRoutes);
app.use("/api/categories", categoryRoutes);

app.use((req, res) => {
  res.status(404).json({ message: "API接口不存在" });
});

app.use((err, req, res, next) => {
  res.status(err.statusCode || 500).json({
    status: err.statusCode ? "fail" : "error",
    message: err.message,
  });
});

describe("Auth API", () => {
  let testUser;

  beforeAll(async () => {
    await clearTestDatabase();
  });

  describe("POST /api/auth/register", () => {
    let counter = 1;

    it("should register a new user successfully", async () => {
      const response = await request(app)
        .post("/api/auth/register")
        .send({
          username: `user${counter}`,
          password: "test123456",
          email: `user${counter}@test.com`,
        });

      counter++;

      if (response.statusCode !== 201) {
        console.log(
          "Register error response:",
          JSON.stringify(response.body, null, 2),
        );
      }

      expect(response.statusCode).toBe(201);
      expect(response.body.message).toBe("注册成功");
      expect(response.body.token).toBeDefined();
      expect(response.body.user).toBeDefined();
    });

    it("should return 400 for duplicate username", async () => {
      const testUsername = `dupuser${counter}`;
      counter++;

      await request(app).post("/api/auth/register").send({
        username: testUsername,
        password: "test123456",
        email: `dup1@test.com`,
      });

      const response = await request(app).post("/api/auth/register").send({
        username: testUsername,
        password: "test123456",
        email: `dup2@test.com`,
      });

      expect(response.statusCode).toBe(400);
    });

    it("should return 400 for duplicate email", async () => {
      const testEmail = `dupemail${counter}@test.com`;
      counter++;

      await request(app)
        .post("/api/auth/register")
        .send({
          username: `email1_${counter}`,
          password: "test123456",
          email: testEmail,
        });

      const response = await request(app)
        .post("/api/auth/register")
        .send({
          username: `email2_${counter}`,
          password: "test123456",
          email: testEmail,
        });

      expect(response.statusCode).toBe(400);
    });

    it("should return 400 for invalid input", async () => {
      const response = await request(app).post("/api/auth/register").send({
        username: "ab",
        password: "123",
        email: "invalid-email",
      });

      expect(response.statusCode).toBe(400);
      expect(response.body.errors || response.body).toBeDefined();
    });
  });

  describe("POST /api/auth/login", () => {
    beforeAll(async () => {
      testUser = await createTestUser({
        username: "logintest",
        email: "logintest@test.com",
        password: "login123456",
      });
    });

    it("should login with correct credentials", async () => {
      const response = await request(app).post("/api/auth/login").send({
        username: "logintest",
        password: "login123456",
      });

      expect(response.statusCode).toBe(200);
      expect(response.body.message).toBe("登录成功");
      expect(response.body.token).toBeDefined();
      expect(response.body.user).toBeDefined();
      expect(response.body.user.username).toBe("logintest");
    });

    it("should login with email", async () => {
      const response = await request(app).post("/api/auth/login").send({
        username: "logintest@test.com",
        password: "login123456",
      });

      expect(response.statusCode).toBe(200);
      expect(response.body.message).toBe("登录成功");
    });

    it("should return 401 for wrong password", async () => {
      const response = await request(app).post("/api/auth/login").send({
        username: "logintest",
        password: "wrongpassword",
      });

      expect(response.statusCode).toBe(401);
      expect(response.body.message).toBe("用户名或密码错误");
    });

    it("should return 401 for non-existent user", async () => {
      const response = await request(app).post("/api/auth/login").send({
        username: "nonexistent",
        password: "test123456",
      });

      expect(response.statusCode).toBe(401);
    });

    it("should return 400 for missing credentials", async () => {
      const response = await request(app).post("/api/auth/login").send({
        username: "testuser",
      });

      expect(response.statusCode).toBe(400);
    });
  });
});

describe("Health and Public APIs", () => {
  describe("GET /api/health", () => {
    it("should return health status", async () => {
      const response = await request(app).get("/api/health");

      expect(response.statusCode).toBe(200);
      expect(response.body.status).toBe("ok");
      expect(response.body.timestamp).toBeDefined();
    });
  });

  describe("GET /api/categories", () => {
    it("should return categories without authentication", async () => {
      const response = await request(app).get("/api/categories");

      expect(response.statusCode).toBe(200);
      expect(response.body.categories).toBeDefined();
      expect(response.body.categories.length).toBeGreaterThan(0);
    });
  });
});
