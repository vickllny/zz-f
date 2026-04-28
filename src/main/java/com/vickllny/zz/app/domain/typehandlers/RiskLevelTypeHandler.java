package com.vickllny.zz.app.domain.typehandlers;

import com.vickllny.zz.app.domain.enums.EnumCodeUtil;
import com.vickllny.zz.app.domain.enums.RiskLevel;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

@MappedTypes(RiskLevel.class)
public class RiskLevelTypeHandler extends BaseTypeHandler<RiskLevel> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, RiskLevel parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.getCode());
    }

    @Override
    public RiskLevel getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String code = rs.getString(columnName);
        return code == null ? null : EnumCodeUtil.fromCode(RiskLevel.class, code);
    }

    @Override
    public RiskLevel getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String code = rs.getString(columnIndex);
        return code == null ? null : EnumCodeUtil.fromCode(RiskLevel.class, code);
    }

    @Override
    public RiskLevel getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String code = cs.getString(columnIndex);
        return code == null ? null : EnumCodeUtil.fromCode(RiskLevel.class, code);
    }
}
