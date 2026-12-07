const { validationResult } = require('express-validator');

const validate = (req, res, next) => {
  const errors = validationResult(req);
  if (!errors.isEmpty()) {
    const errList = errors.array();
    return res.status(400).json({
      success: false,
      message: errList[0].msg,
      errors: errList
    });
  }
  next();
};

module.exports = validate;