const mysql = require("mysql");

const db = mysql.createPool({
	host: "127.0.0.1",
	user: "android",
	password: "123456",
	database: "android",
});

const User = {
	// 创建用户
	createUser(username, password) {
		return new Promise((resolve, reject) => {
			sql = "INSERT INTO users(username, password) VALUES (? , ?)";
			db.query(sql, [username, password], (err, results) => {
				if (err) {
					reject("error");
				} else {
					resolve(results);
				}
			});
		});
	},

	// 用户登录
	userLogin(username) {
		return new Promise((resolve, reject) => {
			sql = "SELECT password FROM users where username = ? ";
			db.query(sql, username, (err, results) => {
                if(err){
                    reject(err);
                }else{
                    resolve(results);
                }
            });
		});
	},

	// 修改用户信息
	editUser(username, params, value) {
		return new Promise((resolve, reject) => {
            let sql;
			let sql1 = "UPDATE users SET username = ? WHERE username = ?";
            let sql2 = "UPDATE users SET password = ? WHERE username = ?";

            switch(params){
                case "username": sql = sql1; break;
                case "password": sql = sql2; break;
                default: sql = sql2; break;
            }

            db.query(sql, [value, username], (err, results) =>{
                if(err){
                    reject(err);
                }else{
                    resolve("success");
                }
            })
		});
	},

	// 验证用户是否存在
	checkUser(username) {
		return new Promise((resolve, reject) => {
			sql = "SELECT username FROM users WHERE username = ?";
            db.query(sql, username, (err, results) =>{
                if(err){
                    reject(err);
                }else{
                    resolve(results)
                }
            })
		});
	},
};


// 将dao方法导出
module.exports = User;