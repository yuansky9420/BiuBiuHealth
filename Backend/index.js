const express = require("express");
const User = require("./dao");

// 创建express服务
const app = express();

//使用中间件
app.use(express.json()); // 解析 application/json
app.use(express.urlencoded({ extended: true })); // 解析 application/x-www-form-urlencoded

// 监听端口
app.listen(8080, function () {
	console.log("Express服务 http://127.0.0.1");
});

// 创建路由

/*
 * @ 注册路由 post
 * @ 参数：username: 用户名 string类型  password:密码 string类型
 * @ 返回: 成功: {code: 200, msg: "success"}
 * @ 失败: {code: 400, msg: "failed"} 格式: json
 */
app.post("/reg", async (req, res) => {
	data = req.body;
	let username, password;

	if ("username" in data && "password" in data) {
		username = data.username;
		password = data.password;
		

		if (username == "" || password == "") {
			res.send(
				JSON.stringify({
					code: 400,
					msg: "failed",
				})
			);
		} else {
			let isRepResult = await User.checkUser(username);
			if (isRepResult != 0) {
				res.send(
					JSON.stringify({
						code: 400,
						msg: "failed",
					})
				);
			} else {
				let result = await User.createUser(username, password);
				res.send(
					JSON.stringify({
						code: 200,
						msg: "success",
					})
				);
			}
		}
	} else {
		res.send(
			JSON.stringify({
				code: 400,
				msg: "failed",
			})
		);
	}
});

/*
 * @ 登录路由 post
 * @ 参数：username: 用户名 string类型  password:密码 string类型
 * @ 返回: 成功: {code: 400, msg: "success"}
 * @ 失败: {code: 400, msg: "failed"} 格式: json
 */
app.post("/login", async (req, res) => {
	data = req.body;
	let username, password;

	if ("username" in data && "password" in data) {
		username = data.username;
		password = data.password;

		if (username == "" || password == "") {
			res.send(
				JSON.stringify({
					code: 400,
					msg: "failed",
				})
			);
		} else {
			let isRepResult = await User.checkUser(username);
			if (isRepResult != 0) {
				let result = await User.userLogin(username);
				if (result[0].password == password) {
					res.send(
						JSON.stringify({
							code: 200,
							msg: "success",
						})
					);
				} else {
					res.send(
						JSON.stringify({
							code: 400,
							msg: "failed",
						})
					);
				}
			} else {
				res.send(
					JSON.stringify({
						code: 400,
						msg: "failed",
					})
				);
			}
		}
	} else {
		res.send(
			JSON.stringify({
				code: 400,
				msg: "failed",
			})
		);
	}
});

/*
 * @ 信息修改路由 post
 * @ 参数：username: 用户名 string 类型 params: 参数 string类型 value: 值 类型string
 * @ 返回: 成功: {code: 400, msg: "success", code: "xxx"}
 * @ 失败: {code: 400, msg: "failed", code: "0"} 格式: json
 */
app.post("/edit", async (req, res) => {
	data = req.body;
	let username, params, value;

	if ("username" in data && "value" in data && "params" in data) {
		username = data.username;
		params = data.params;
		value = data.value;

		if (username == "" || params == "" || value == "") {
			res.send(
				JSON.stringify({
					code: 400,
					msg: "failed1",
				})
			);
		} else {
			let isRepResult = await User.checkUser(username);
			if (isRepResult != 0) {
				let result = await User.editUser(username, params, value);
                res.send(
					JSON.stringify({
						code: 200,
						msg: "success",
					})
				);
			} else {
				res.send(
					JSON.stringify({
						code: 400,
						msg: "failed2",
					})
				);
			}
		}
	} else {
		res.send(
			JSON.stringify({
				code: 400,
				msg: "failed3",
			})
		);
	}
});
